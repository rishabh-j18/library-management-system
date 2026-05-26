package com.tcs.lms.issuance.controller;

import com.tcs.lms.issuance.dto.request.ApplyCreditsRequest;
import com.tcs.lms.issuance.dto.request.IssueBookRequest;
import com.tcs.lms.issuance.dto.request.ReturnBookRequest;
import com.tcs.lms.issuance.dto.response.FineDetailsResponse;
import com.tcs.lms.issuance.dto.response.FinePreviewResponse;
import com.tcs.lms.issuance.dto.response.IssueRecordResponse;
import com.tcs.lms.issuance.dto.response.ReturnResponse;
import com.tcs.lms.issuance.dto.response.StaffSummaryResponse;
import com.tcs.lms.issuance.service.IssuanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * Book borrowing lifecycle endpoints (spec ISS-01 to ISS-12).
 *
 * <p>The acting staff member's id comes from the Gateway-forwarded
 * {@code X-Staff-Id} header (spec ISS-01: "staffId from JWT header"). A dev
 * fallback header default is provided so the service is testable directly.</p>
 */
@RestController
@RequestMapping("/api/issue")
@RequiredArgsConstructor
@Tag(name = "Issuance", description = "Issue, return, fines, credits, and issue reporting")
public class IssueController {

    private static final String STAFF_ID_HEADER = "X-Staff-Id";

    private final IssuanceService issuanceService;

    // ---- ISS-01 -------------------------------------------------------

    @PostMapping
    @Operation(summary = "Issue book", description = "Issue an AVAILABLE copy; sets a 14-day due date and flips the copy to ISSUED.")
    public ResponseEntity<IssueRecordResponse> issue(
            @RequestHeader(value = STAFF_ID_HEADER, required = false, defaultValue = "system") String staffId,
            @Valid @RequestBody IssueBookRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(issuanceService.issueBook(request.getCopyId(), staffId));
    }

    // ---- ISS-02 -------------------------------------------------------

    @PostMapping("/return")
    @Operation(summary = "Return book", description = "Return a copy, calculate the fine, and surface available credits if a fine is due.")
    public ResponseEntity<ReturnResponse> returnBook(
            @RequestHeader(value = STAFF_ID_HEADER, required = false, defaultValue = "system") String staffId,
            @Valid @RequestBody ReturnBookRequest request) {
        return ResponseEntity.ok(issuanceService.returnBook(request.getCopyId(), staffId));
    }

    // ---- ISS-03 -------------------------------------------------------

    @PostMapping("/{id}/apply-credits")
    @Operation(summary = "Apply credits to fine", description = "Manual: deducts credits via Analytics and reduces the final fine.")
    public ResponseEntity<IssueRecordResponse> applyCredits(
            @RequestHeader(value = STAFF_ID_HEADER, required = false, defaultValue = "system") String staffId,
            @PathVariable Long id,
            @Valid @RequestBody ApplyCreditsRequest request) {
        return ResponseEntity.ok(issuanceService.applyCredits(id, request.getCreditsToApply(), staffId));
    }

    // ---- ISS-04 -------------------------------------------------------

    @PutMapping("/{id}/pay-fine")
    @Operation(summary = "Mark fine paid", description = "Records physical cash collection of the final fine. Irreversible.")
    public ResponseEntity<IssueRecordResponse> payFine(
            @RequestHeader(value = STAFF_ID_HEADER, required = false, defaultValue = "system") String staffId,
            @PathVariable Long id) {
        return ResponseEntity.ok(issuanceService.payFine(id, staffId));
    }

    // ---- ISS-05 -------------------------------------------------------

    @GetMapping("/{id}/preview-fine")
    @Operation(summary = "Preview fine", description = "Current fine if the book were returned today, without returning it.")
    public ResponseEntity<FinePreviewResponse> previewFine(@PathVariable Long id) {
        return ResponseEntity.ok(issuanceService.previewFine(id));
    }

    // ---- ISS-06 -------------------------------------------------------

    @GetMapping("/issued")
    @Operation(summary = "List currently issued")
    public ResponseEntity<List<IssueRecordResponse>> issued() {
        return ResponseEntity.ok(issuanceService.getIssued());
    }

    @GetMapping("/returned")
    @Operation(summary = "List returned")
    public ResponseEntity<List<IssueRecordResponse>> returned() {
        return ResponseEntity.ok(issuanceService.getReturned());
    }

    @GetMapping("/all")
    @Operation(summary = "List all records", description = "Optional ?from= & ?to= issue-date window.")
    public ResponseEntity<List<IssueRecordResponse>> all(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(issuanceService.getAll(from, to));
    }

    // ---- ISS-07 -------------------------------------------------------

    @GetMapping("/member/{staffId}")
    @Operation(summary = "Staff's current issues", description = "Currently issued books by this staff member (spec D-11: member = staff).")
    public ResponseEntity<List<IssueRecordResponse>> staffCurrent(@PathVariable String staffId) {
        return ResponseEntity.ok(issuanceService.getStaffCurrent(staffId));
    }

    @GetMapping("/member/{staffId}/all")
    @Operation(summary = "Staff's full history")
    public ResponseEntity<List<IssueRecordResponse>> staffHistory(@PathVariable String staffId) {
        return ResponseEntity.ok(issuanceService.getStaffHistory(staffId));
    }

    // ---- ISS-08 -------------------------------------------------------

    @GetMapping("/{id}/fine")
    @Operation(summary = "Fine details", description = "Final fine breakdown after return.")
    public ResponseEntity<FineDetailsResponse> fineDetails(@PathVariable Long id) {
        return ResponseEntity.ok(issuanceService.getFineDetails(id));
    }

    // ---- ISS-09 -------------------------------------------------------

    @GetMapping("/overdue")
    @Operation(summary = "Overdue list", description = "All ISSUED records with dueDate before today.")
    public ResponseEntity<List<IssueRecordResponse>> overdue() {
        return ResponseEntity.ok(issuanceService.getOverdue());
    }

    // ---- ISS-12 (report data) -----------------------------------------

    @GetMapping("/fines")
    @Operation(summary = "Fine report data", description = "Records with an outstanding/known fine; optional ?finePaid= & date window.")
    public ResponseEntity<List<IssueRecordResponse>> fines(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) Boolean finePaid) {
        return ResponseEntity.ok(issuanceService.getFines(from, to, finePaid));
    }

    @GetMapping("/staff-summary")
    @Operation(summary = "Staff activity summary data", description = "Per-staff transaction counts for Analytics (spec ISS-12).")
    public ResponseEntity<List<StaffSummaryResponse>> staffSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(issuanceService.getStaffSummary(from, to));
    }
}
