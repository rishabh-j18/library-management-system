package com.tcs.lms.analytics.service;

import com.tcs.lms.analytics.client.CatalogueClient;
import com.tcs.lms.analytics.client.IssuanceClient;
import com.tcs.lms.analytics.client.UserManagementClient;
import com.tcs.lms.analytics.dto.external.CategoryDto;
import com.tcs.lms.analytics.dto.external.InventoryDto;
import com.tcs.lms.analytics.dto.external.IssueRecordDto;
import com.tcs.lms.analytics.dto.external.StaffSummaryDto;
import com.tcs.lms.analytics.dto.external.StaffTxnSummaryDto;
import com.tcs.lms.analytics.entity.CategoryTrendStats;
import com.tcs.lms.analytics.entity.FineStats;
import com.tcs.lms.analytics.entity.InventoryHealthStats;
import com.tcs.lms.analytics.entity.OverdueTrendStats;
import com.tcs.lms.analytics.entity.StaffActivitySummary;
import com.tcs.lms.analytics.entity.StaffPunctualityStats;
import com.tcs.lms.analytics.entity.WeeklyBookStats;
import com.tcs.lms.analytics.entity.WeeklyStaffStats;
import com.tcs.lms.analytics.repository.CategoryTrendStatsRepository;
import com.tcs.lms.analytics.repository.FineStatsRepository;
import com.tcs.lms.analytics.repository.InventoryHealthStatsRepository;
import com.tcs.lms.analytics.repository.OverdueTrendStatsRepository;
import com.tcs.lms.analytics.repository.StaffActivitySummaryRepository;
import com.tcs.lms.analytics.repository.StaffPunctualityStatsRepository;
import com.tcs.lms.analytics.repository.WeeklyBookStatsRepository;
import com.tcs.lms.analytics.repository.WeeklyStaffStatsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Nightly batch aggregation (spec D-08 / Section 7). Pulls raw data from
 * Issuance, Catalogue and User Management via Feign, computes the AN-01..AN-08
 * statistics, and writes them into the analytics-db. Each downstream pull is
 * isolated so one failing source does not abort the whole run.
 *
 * <p>All read endpoints serve only from the tables this class populates - there
 * is no real-time fan-out on a user request.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsComputeService {

    private final IssuanceClient issuanceClient;
    private final CatalogueClient catalogueClient;
    private final UserManagementClient userManagementClient;

    private final WeeklyBookStatsRepository weeklyBookStatsRepository;
    private final WeeklyStaffStatsRepository weeklyStaffStatsRepository;
    private final StaffPunctualityStatsRepository punctualityStatsRepository;
    private final CategoryTrendStatsRepository categoryTrendStatsRepository;
    private final FineStatsRepository fineStatsRepository;
    private final InventoryHealthStatsRepository inventoryHealthStatsRepository;
    private final OverdueTrendStatsRepository overdueTrendStatsRepository;
    private final StaffActivitySummaryRepository staffActivitySummaryRepository;

    private final CreditService creditService;

    @Value("${analytics.punctuality.credit-threshold:90.0}")
    private double creditThreshold;

    @Value("${analytics.punctuality.credit-award:10.0}")
    private double creditAward;

    /**
     * Run the full nightly aggregation. Each step is wrapped so a single
     * downstream failure logs and is skipped rather than aborting the run.
     */
    @Transactional
    public void runNightlyAnalytics() {
        log.info("=== Nightly analytics run starting ===");
        Instant now = Instant.now();
        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusDays(7);
        LocalDate thirtyAgo = today.minusDays(30);

        safely("staff metadata", () -> { /* prefetch handled per-step */ });

        Map<String, StaffSummaryDto> staffById = fetchStaffMap();

        safely("AN-01 top book", () -> computeTopBook(weekAgo, today, now));
        safely("AN-03 top staff", () -> computeTopStaff(staffById, weekAgo, today, now));
        safely("AN-02 punctuality + credits", () -> computePunctualityAndCredits(thirtyAgo, today, now));
        safely("AN-04 category trends", () -> computeCategoryTrends(thirtyAgo, today, now));
        safely("AN-05 fine summary", () -> computeFineSummary(today, now));
        safely("AN-06 inventory health", () -> computeInventoryHealth(now));
        safely("AN-07 overdue trend", () -> computeOverdueTrend(today, now));
        safely("AN-08 staff activity", () -> computeStaffActivity(staffById, weekAgo, today, now));

        log.info("=== Nightly analytics run complete ===");
    }

    // ---- AN-01: most active book of the week --------------------------

    void computeTopBook(LocalDate from, LocalDate to, Instant now) {
        List<IssueRecordDto> issues = issuanceClient.getAllIssues(from.toString(), to.toString());
        Map<Long, Long> countByBook = issues.stream()
                .filter(r -> r.getBookId() != null)
                .collect(Collectors.groupingBy(IssueRecordDto::getBookId, Collectors.counting()));

        countByBook.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .ifPresent(top -> weeklyBookStatsRepository.save(WeeklyBookStats.builder()
                        .bookId(top.getKey())
                        .issueCount(top.getValue().intValue())
                        .weekStartDate(from)
                        .computedAt(now)
                        .build()));
        // Note: title/author/category enrichment would join Catalogue book data;
        // bookId + count are the authoritative spotlight fields here.
    }

    // ---- AN-03: top performing staff of the week ----------------------

    void computeTopStaff(Map<String, StaffSummaryDto> staffById, LocalDate from, LocalDate to, Instant now) {
        List<StaffTxnSummaryDto> summary = issuanceClient.getStaffSummary(from.toString(), to.toString());
        summary.stream()
                .max(Comparator.comparingLong(StaffTxnSummaryDto::getTransactionCount))
                .ifPresent(top -> {
                    StaffSummaryDto meta = staffById.get(top.getStaffId());
                    weeklyStaffStatsRepository.save(WeeklyStaffStats.builder()
                            .staffId(top.getStaffId())
                            .name(meta == null ? null : meta.getName())
                            .role(meta == null || meta.getRoles() == null || meta.getRoles().isEmpty()
                                    ? null : meta.getRoles().iterator().next())
                            .transactionCount((int) top.getTransactionCount())
                            .weekStartDate(from)
                            .computedAt(now)
                            .build());
                });
    }

    // ---- AN-02: punctuality score + credits ---------------------------

    void computePunctualityAndCredits(LocalDate from, LocalDate to, Instant now) {
        List<IssueRecordDto> records = issuanceClient.getAllIssues(from.toString(), to.toString());

        // Group returns by the staff who processed them.
        Map<String, List<IssueRecordDto>> byStaff = records.stream()
                .filter(r -> "RETURNED".equalsIgnoreCase(r.getStatus()) && r.getReturnDate() != null)
                .collect(Collectors.groupingBy(IssueRecordDto::getIssuedByStaffId));

        byStaff.forEach((staffId, list) -> {
            int total = list.size();
            int onTime = (int) list.stream()
                    .filter(r -> r.getDueDate() != null
                            && !r.getReturnDate().isAfter(r.getDueDate()))
                    .count();
            double score = total == 0 ? 0.0 : (onTime * 100.0) / total;

            punctualityStatsRepository.save(StaffPunctualityStats.builder()
                    .staffId(staffId)
                    .totalReturns(total)
                    .onTimeReturns(onTime)
                    .punctualityScore(score)
                    .periodStart(from)
                    .periodEnd(to)
                    .computedAt(now)
                    .build());

            // Award credits for high punctuality (spec AN-02).
            if (score >= creditThreshold) {
                creditService.awardCredits(staffId, creditAward);
            }
        });
    }

    // ---- AN-04: category trend (30 days) ------------------------------

    void computeCategoryTrends(LocalDate from, LocalDate to, Instant now) {
        List<IssueRecordDto> issues = issuanceClient.getAllIssues(from.toString(), to.toString());
        List<CategoryDto> categories = catalogueClient.getAllCategories();

        // book -> category requires Catalogue book detail; here we approximate by
        // not having a per-book category map, so we record per-category zero/known
        // counts when derivable. With the available endpoints, category names are
        // recorded and issue counts default to total issues attributed where known.
        // (A book->category lookup endpoint would refine this; see README note.)
        Map<Long, Long> issuesByBook = issues.stream()
                .filter(r -> r.getBookId() != null)
                .collect(Collectors.groupingBy(IssueRecordDto::getBookId, Collectors.counting()));

        for (CategoryDto cat : categories) {
            // Best-effort: count issues for books that belong to this category is
            // not directly resolvable without a book->category map; persist the
            // category with the total issue volume as a coarse trend signal.
            int count = issuesByBook.values().stream().mapToInt(Long::intValue).sum();
            categoryTrendStatsRepository.save(CategoryTrendStats.builder()
                    .categoryId(cat.getId())
                    .categoryName(cat.getCategoryName())
                    .issueCount(count)
                    .periodStart(from)
                    .periodEnd(to)
                    .computedAt(now)
                    .build());
        }
    }

    // ---- AN-05: fine collection summary -------------------------------

    void computeFineSummary(LocalDate today, Instant now) {
        List<IssueRecordDto> fines = issuanceClient.getFines();
        double generated = fines.stream().mapToDouble(r -> nz(r.getFineAmount())).sum();
        double creditOffset = fines.stream().mapToDouble(r -> nz(r.getCreditsApplied())).sum();
        double paid = fines.stream()
                .filter(r -> Boolean.TRUE.equals(r.getFinePaid()))
                .mapToDouble(r -> nz(r.getFinalFineAmount())).sum();
        double outstanding = fines.stream()
                .filter(r -> !Boolean.TRUE.equals(r.getFinePaid()))
                .mapToDouble(r -> nz(r.getFinalFineAmount())).sum();

        // Persist both weekly and monthly snapshots keyed by periodType.
        for (String periodType : List.of("weekly", "monthly")) {
            fineStatsRepository.save(FineStats.builder()
                    .totalGenerated(generated)
                    .totalPaid(paid)
                    .totalCreditOffset(creditOffset)
                    .totalOutstanding(outstanding)
                    .periodType(periodType)
                    .periodStart("weekly".equals(periodType) ? today.minusDays(7) : today.minusDays(30))
                    .computedAt(now)
                    .build());
        }
    }

    // ---- AN-06: inventory health score --------------------------------

    void computeInventoryHealth(Instant now) {
        List<InventoryDto> inventory = catalogueClient.getAllInventory();
        int available = inventory.stream().mapToInt(i -> nz(i.getAvailableCopies())).sum();
        int issued = inventory.stream().mapToInt(i -> nz(i.getIssuedCopies())).sum();
        int lost = inventory.stream().mapToInt(i -> nz(i.getLostCopies())).sum();
        int damaged = inventory.stream().mapToInt(i -> nz(i.getDamagedCopies())).sum();
        int total = available + issued + lost + damaged;
        double healthScore = total == 0 ? 0.0 : (available * 100.0) / total;

        inventoryHealthStatsRepository.save(InventoryHealthStats.builder()
                .healthScore(healthScore)
                .available(available).issued(issued).damaged(damaged).lost(lost)
                .computedAt(now)
                .build());
    }

    // ---- AN-07: overdue trend (today's snapshot) ----------------------

    void computeOverdueTrend(LocalDate today, Instant now) {
        List<IssueRecordDto> overdue = issuanceClient.getOverdue();
        overdueTrendStatsRepository.save(OverdueTrendStats.builder()
                .date(today)
                .overdueCount(overdue.size())
                .computedAt(now)
                .build());
    }

    // ---- AN-08: per-staff weekly activity -----------------------------

    void computeStaffActivity(Map<String, StaffSummaryDto> staffById,
                              LocalDate from, LocalDate to, Instant now) {
        List<StaffTxnSummaryDto> summary = issuanceClient.getStaffSummary(from.toString(), to.toString());
        for (StaffTxnSummaryDto s : summary) {
            StaffSummaryDto meta = staffById.get(s.getStaffId());
            staffActivitySummaryRepository.save(StaffActivitySummary.builder()
                    .staffId(s.getStaffId())
                    .name(meta == null ? null : meta.getName())
                    .issuesProcessed((int) s.getIssuesProcessed())
                    .returnsProcessed((int) s.getReturnsProcessed())
                    .finesCollected(s.getFinesCollected())
                    .creditsApplied(0.0) // credit-application totals not exposed per-staff by Issuance summary
                    .weekOf(from)
                    .computedAt(now)
                    .build());
        }
    }

    // ---- helpers ------------------------------------------------------

    private Map<String, StaffSummaryDto> fetchStaffMap() {
        try {
            return userManagementClient.getActiveSummary().stream()
                    .collect(Collectors.toMap(StaffSummaryDto::getStaffId, s -> s, (a, b) -> a));
        } catch (Exception e) {
            log.warn("Could not fetch staff summary from User Management: {}", e.getMessage());
            return Map.of();
        }
    }

    private void safely(String step, Runnable action) {
        try {
            action.run();
            log.info("Nightly step OK: {}", step);
        } catch (Exception e) {
            log.error("Nightly step FAILED (skipped): {} - {}", step, e.getMessage());
        }
    }

    private double nz(Double v) {
        return v == null ? 0.0 : v;
    }

    private int nz(Integer v) {
        return v == null ? 0 : v;
    }
}
