package com.tcs.lms.issuance.service;

import com.tcs.lms.issuance.client.AnalyticsClient;
import com.tcs.lms.issuance.client.CatalogueClient;
import com.tcs.lms.issuance.dto.request.CopyUpdateRequest;
import com.tcs.lms.issuance.dto.request.DeductCreditsRequest;
import com.tcs.lms.issuance.dto.response.CopyDto;
import com.tcs.lms.issuance.dto.response.CreditBalanceDto;
import com.tcs.lms.issuance.dto.response.FineDetailsResponse;
import com.tcs.lms.issuance.dto.response.FinePreviewResponse;
import com.tcs.lms.issuance.dto.response.IssueRecordResponse;
import com.tcs.lms.issuance.dto.response.ReturnResponse;
import com.tcs.lms.issuance.dto.response.StaffSummaryResponse;
import com.tcs.lms.issuance.entity.IssueRecord;
import com.tcs.lms.issuance.entity.IssueStatus;
import com.tcs.lms.issuance.exception.BusinessRuleException;
import com.tcs.lms.issuance.exception.ResourceNotFoundException;
import com.tcs.lms.issuance.repository.IssueRecordRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Core book borrowing lifecycle (spec Section 4.4, ISS-01 to ISS-12).
 *
 * <p>Coordinates with Catalogue (copy status) and Analytics (credits) via Feign,
 * persists IssueRecords, computes fines, and writes the append-only audit log.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IssuanceService {

    private final IssueRecordRepository issueRepository;
    private final CatalogueClient catalogueClient;
    private final AnalyticsClient analyticsClient;
    private final FineCalculator fineCalculator;
    private final AuditService auditService;

    private static final String COPY_AVAILABLE = "AVAILABLE";
    private static final String COPY_ISSUED = "ISSUED";

    // =====================================================================
    // ISS-01 - Issue Book
    // =====================================================================

    @Transactional
    public IssueRecordResponse issueBook(Long copyId, String staffId) {
        // Verify the copy exists and is AVAILABLE (via Catalogue).
        CopyDto copy = fetchCopy(copyId);
        if (!COPY_AVAILABLE.equalsIgnoreCase(copy.getStatus())) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "Copy is not available");
        }

        LocalDate issueDate = LocalDate.now();
        IssueRecord record = IssueRecord.builder()
                .copyId(copyId)
                .bookId(copy.getBookId())
                .issuedByStaffId(staffId)
                .issueDate(issueDate)
                .dueDate(fineCalculator.dueDateFrom(issueDate))
                .status(IssueStatus.ISSUED)
                .build();
        IssueRecord saved = issueRepository.save(record);

        // Flip copy status -> ISSUED in Catalogue.
        flipCopyStatus(copy, COPY_ISSUED);

        auditService.record(AuditService.BOOK_ISSUED, String.valueOf(saved.getId()), staffId,
                "Issued copyId=" + copyId);
        log.info("Issued copyId={} to staffId={} (recordId={})", copyId, staffId, saved.getId());
        return toResponse(saved);
    }

    // =====================================================================
    // ISS-02 - Return Book (calculate fine, check credits)
    // =====================================================================

    @Transactional
    public ReturnResponse returnBook(Long copyId, String staffId) {
        IssueRecord record = issueRepository
                .findFirstByCopyIdAndStatus(copyId, IssueStatus.ISSUED)
                .orElseThrow(() -> new ResourceNotFoundException("No open issue record for this copy"));

        LocalDate returnDate = LocalDate.now();
        double fine = fineCalculator.calculateFine(record.getDueDate(), returnDate);

        record.setReturnDate(returnDate);
        record.setStatus(IssueStatus.RETURNED);
        record.setFineAmount(fine);
        record.setFinalFineAmount(fine); // before any credits applied
        IssueRecord saved = issueRepository.save(record);

        // Flip copy status -> AVAILABLE in Catalogue.
        returnCopyInCatalogue(copyId);

        auditService.record(AuditService.BOOK_RETURNED, String.valueOf(saved.getId()), staffId,
                "Returned copyId=" + copyId + " fine=" + fine);

        // If a fine is due, surface available credits so the Librarian can decide.
        Double availableCredits = null;
        Double applicableCredits = null;
        String message = fine > 0 ? "Fine due" : "Returned on time";
        if (fine > 0) {
            CreditBalanceDto credits = fetchCreditsSafe(record.getIssuedByStaffId());
            if (credits != null && credits.getCreditBalance() != null && credits.getCreditBalance() > 0) {
                availableCredits = credits.getCreditBalance();
                applicableCredits = Math.min(availableCredits, fine);
                message = "Fine due; credits available - Librarian may apply credits";
            }
        }

        log.info("Returned copyId={} (recordId={}) fine={}", copyId, saved.getId(), fine);
        return ReturnResponse.builder()
                .record(toResponse(saved))
                .fineAmount(fine)
                .availableCredits(availableCredits)
                .applicableCredits(applicableCredits)
                .message(message)
                .build();
    }

    // =====================================================================
    // ISS-03 - Apply Credits to Fine (manual confirmation)
    // =====================================================================

    @Transactional
    public IssueRecordResponse applyCredits(Long recordId, double creditsToApply, String staffId) {
        IssueRecord record = require(recordId);

        if (record.getStatus() != IssueStatus.RETURNED || record.getFineAmount() <= 0) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                    "Credits can only be applied to a returned record with a fine");
        }
        if (creditsToApply > record.getFineAmount()) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "Credits exceed fine amount");
        }

        // Check + deduct credits via Analytics.
        CreditBalanceDto credits = fetchCreditsSafe(record.getIssuedByStaffId());
        double available = (credits == null || credits.getCreditBalance() == null) ? 0.0 : credits.getCreditBalance();
        if (creditsToApply > available) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "Insufficient credits");
        }
        deductCredits(record.getIssuedByStaffId(), creditsToApply);

        record.setCreditsApplied(record.getCreditsApplied() + creditsToApply);
        record.setFinalFineAmount(Math.max(0, record.getFineAmount() - record.getCreditsApplied()));
        IssueRecord saved = issueRepository.save(record);

        auditService.record(AuditService.CREDITS_APPLIED, String.valueOf(recordId), staffId,
                "Applied credits=" + creditsToApply + " finalFine=" + saved.getFinalFineAmount());
        log.info("Applied {} credits to recordId={}; finalFine={}",
                creditsToApply, recordId, saved.getFinalFineAmount());
        return toResponse(saved);
    }

    // =====================================================================
    // ISS-04 - Fine Payment Tracking
    // =====================================================================

    @Transactional
    public IssueRecordResponse payFine(Long recordId, String staffId) {
        IssueRecord record = require(recordId);

        if (record.getStatus() != IssueStatus.RETURNED) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "Record is not returned");
        }
        if (record.getFinalFineAmount() <= 0) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "No outstanding fine to pay");
        }
        if (Boolean.TRUE.equals(record.getFinePaid())) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "Fine already paid");
        }

        record.setFinePaid(true);
        record.setFinePaidDate(LocalDate.now());
        IssueRecord saved = issueRepository.save(record);

        auditService.record(AuditService.FINE_PAID, String.valueOf(recordId), staffId,
                "Fine paid: " + saved.getFinalFineAmount());
        log.info("Fine paid for recordId={} amount={}", recordId, saved.getFinalFineAmount());
        return toResponse(saved);
    }

    // =====================================================================
    // ISS-05 - Fine Preview (without return)
    // =====================================================================

    @Transactional(readOnly = true)
    public FinePreviewResponse previewFine(Long recordId) {
        IssueRecord record = require(recordId);
        LocalDate today = LocalDate.now();
        long overdue = fineCalculator.daysOverdue(record.getDueDate(), today);
        double fine = fineCalculator.calculateFine(record.getDueDate(), today);
        return FinePreviewResponse.builder()
                .currentFineAmount(fine)
                .daysOverdue(overdue)
                .dueDate(record.getDueDate())
                .build();
    }

    // =====================================================================
    // ISS-06 / ISS-07 / ISS-09 / ISS-10 - Reads, filters, overdue
    // =====================================================================

    @Transactional(readOnly = true)
    public List<IssueRecordResponse> getIssued() {
        return map(issueRepository.findByStatus(IssueStatus.ISSUED));
    }

    @Transactional(readOnly = true)
    public List<IssueRecordResponse> getReturned() {
        return map(issueRepository.findByStatus(IssueStatus.RETURNED));
    }

    @Transactional(readOnly = true)
    public List<IssueRecordResponse> getAll(LocalDate from, LocalDate to) {
        if (from == null && to == null) {
            return map(issueRepository.findAll());
        }
        return map(issueRepository.findByIssueDateRange(from, to));
    }

    @Transactional(readOnly = true)
    public List<IssueRecordResponse> getOverdue() {
        return map(issueRepository.findOverdue(LocalDate.now()));
    }

    @Transactional(readOnly = true)
    public List<IssueRecordResponse> getStaffCurrent(String staffId) {
        return map(issueRepository.findByIssuedByStaffIdAndStatus(staffId, IssueStatus.ISSUED));
    }

    @Transactional(readOnly = true)
    public List<IssueRecordResponse> getStaffHistory(String staffId) {
        return map(issueRepository.findByIssuedByStaffId(staffId));
    }

    // =====================================================================
    // ISS-08 - Fine Details
    // =====================================================================

    @Transactional(readOnly = true)
    public FineDetailsResponse getFineDetails(Long recordId) {
        IssueRecord r = require(recordId);
        return FineDetailsResponse.builder()
                .fineAmount(r.getFineAmount())
                .creditsApplied(r.getCreditsApplied())
                .finalFineAmount(r.getFinalFineAmount())
                .finePaid(r.getFinePaid())
                .build();
    }

    // =====================================================================
    // ISS-12 - Report data: fines + staff summary
    // =====================================================================

    @Transactional(readOnly = true)
    public List<IssueRecordResponse> getFines(LocalDate from, LocalDate to, Boolean finePaid) {
        // Filter fines, optionally constrained by paid flag and issue-date window.
        List<IssueRecord> fines = issueRepository.findFines(finePaid);
        if (from != null || to != null) {
            fines = fines.stream()
                    .filter(r -> (from == null || !r.getIssueDate().isBefore(from))
                            && (to == null || !r.getIssueDate().isAfter(to)))
                    .toList();
        }
        return map(fines);
    }

    /** Per-staff transaction summary for Analytics (spec ISS-12, AN-03/AN-08). */
    @Transactional(readOnly = true)
    public List<StaffSummaryResponse> getStaffSummary(LocalDate from, LocalDate to) {
        List<IssueRecord> records = (from == null && to == null)
                ? issueRepository.findAll()
                : issueRepository.findByIssueDateRange(from, to);

        Map<String, List<IssueRecord>> byStaff = records.stream()
                .collect(Collectors.groupingBy(IssueRecord::getIssuedByStaffId));

        List<StaffSummaryResponse> summaries = new ArrayList<>();
        byStaff.forEach((staffId, list) -> {
            long issues = list.size();
            long returns = list.stream().filter(r -> r.getStatus() == IssueStatus.RETURNED).count();
            double finesCollected = list.stream()
                    .filter(r -> Boolean.TRUE.equals(r.getFinePaid()))
                    .mapToDouble(IssueRecord::getFinalFineAmount).sum();
            summaries.add(StaffSummaryResponse.builder()
                    .staffId(staffId)
                    .issuesProcessed(issues)
                    .returnsProcessed(returns)
                    .transactionCount(issues + returns)
                    .finesCollected(finesCollected)
                    .build());
        });
        return summaries;
    }

    // =====================================================================
    // Internal: USR-05 active-issue check (used by User Management via Gateway)
    // =====================================================================

    @Transactional(readOnly = true)
    public boolean hasActiveIssues(String staffId) {
        return issueRepository.existsByIssuedByStaffIdAndStatus(staffId, IssueStatus.ISSUED);
    }

    // =====================================================================
    // Helpers
    // =====================================================================

    private CopyDto fetchCopy(Long copyId) {
        try {
            return catalogueClient.getCopy(copyId);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Copy not found");
        }
    }

    private void flipCopyStatus(CopyDto copy, String targetStatus) {
        catalogueClient.updateCopy(CopyUpdateRequest.builder()
                .id(copy.getId())
                .bookId(copy.getBookId())
                .rackNo(copy.getRackNo())
                .status(targetStatus)
                .build());
    }

    private void returnCopyInCatalogue(Long copyId) {
        catalogueClient.returnCopy(copyId);
    }

    private CreditBalanceDto fetchCreditsSafe(String staffId) {
        try {
            return analyticsClient.getCredits(staffId);
        } catch (FeignException e) {
            // Credits are an enhancement; if Analytics is unavailable, proceed
            // without offering credits rather than failing the return.
            log.warn("Could not fetch credits for staffId={} ({}). Proceeding without credits.",
                    staffId, e.getMessage());
            return null;
        }
    }

    private void deductCredits(String staffId, double amount) {
        analyticsClient.deductCredits(staffId, DeductCreditsRequest.builder().amount(amount).build());
    }

    private IssueRecord require(Long id) {
        return issueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Issue record not found"));
    }

    private List<IssueRecordResponse> map(List<IssueRecord> records) {
        return records.stream().map(this::toResponse).toList();
    }

    private IssueRecordResponse toResponse(IssueRecord r) {
        return IssueRecordResponse.builder()
                .id(r.getId()).copyId(r.getCopyId()).bookId(r.getBookId())
                .issuedByStaffId(r.getIssuedByStaffId())
                .issueDate(r.getIssueDate()).dueDate(r.getDueDate()).returnDate(r.getReturnDate())
                .status(r.getStatus().name())
                .fineAmount(r.getFineAmount()).creditsApplied(r.getCreditsApplied())
                .finalFineAmount(r.getFinalFineAmount())
                .finePaid(r.getFinePaid()).finePaidDate(r.getFinePaidDate())
                .build();
    }
}
