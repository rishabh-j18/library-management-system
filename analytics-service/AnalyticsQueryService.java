package com.tcs.lms.analytics.service;

import com.tcs.lms.analytics.dto.response.CategoryTrendResponse;
import com.tcs.lms.analytics.dto.response.FineSummaryResponse;
import com.tcs.lms.analytics.dto.response.InventoryHealthResponse;
import com.tcs.lms.analytics.dto.response.OverdueTrendResponse;
import com.tcs.lms.analytics.dto.response.PunctualityResponse;
import com.tcs.lms.analytics.dto.response.SpotlightResponse;
import com.tcs.lms.analytics.dto.response.StaffActivityResponse;
import com.tcs.lms.analytics.dto.response.TopBookResponse;
import com.tcs.lms.analytics.dto.response.TopStaffResponse;
import com.tcs.lms.analytics.entity.FineStats;
import com.tcs.lms.analytics.entity.InventoryHealthStats;
import com.tcs.lms.analytics.entity.WeeklyBookStats;
import com.tcs.lms.analytics.entity.WeeklyStaffStats;
import com.tcs.lms.analytics.exception.ResourceNotFoundException;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Serves all analytics READ endpoints (spec AN-01..AN-09) <strong>only from the
 * pre-computed analytics-db tables</strong>. Never fans out to other services on
 * a user request (spec D-08) - that work happens in the nightly job. This is what
 * keeps the Spotlight widget loading in milliseconds.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsQueryService {

    private final WeeklyBookStatsRepository weeklyBookStatsRepository;
    private final WeeklyStaffStatsRepository weeklyStaffStatsRepository;
    private final StaffPunctualityStatsRepository punctualityStatsRepository;
    private final CategoryTrendStatsRepository categoryTrendStatsRepository;
    private final FineStatsRepository fineStatsRepository;
    private final InventoryHealthStatsRepository inventoryHealthStatsRepository;
    private final OverdueTrendStatsRepository overdueTrendStatsRepository;
    private final StaffActivitySummaryRepository staffActivitySummaryRepository;

    // ---- AN-01 --------------------------------------------------------

    @Transactional(readOnly = true)
    public TopBookResponse getTopBook() {
        WeeklyBookStats s = weeklyBookStatsRepository.findFirstByOrderByComputedAtDesc()
                .orElseThrow(() -> new ResourceNotFoundException("No spotlight book computed yet"));
        return TopBookResponse.builder()
                .bookId(s.getBookId()).title(s.getTitle()).author(s.getAuthor())
                .category(s.getCategory()).issueCount(s.getIssueCount())
                .weekStartDate(s.getWeekStartDate())
                .build();
    }

    // ---- AN-03 --------------------------------------------------------

    @Transactional(readOnly = true)
    public TopStaffResponse getTopStaff() {
        WeeklyStaffStats s = weeklyStaffStatsRepository.findFirstByOrderByComputedAtDesc()
                .orElseThrow(() -> new ResourceNotFoundException("No spotlight staff computed yet"));
        return TopStaffResponse.builder()
                .staffId(s.getStaffId()).name(s.getName()).role(s.getRole())
                .transactionCount(s.getTransactionCount()).weekStartDate(s.getWeekStartDate())
                .build();
    }

    // ---- AN-06 --------------------------------------------------------

    @Transactional(readOnly = true)
    public InventoryHealthResponse getInventoryHealth() {
        InventoryHealthStats s = inventoryHealthStatsRepository.findFirstByOrderByComputedAtDesc()
                .orElseThrow(() -> new ResourceNotFoundException("No inventory health computed yet"));
        return toHealth(s);
    }

    // ---- AN-09 (aggregated spotlight) ---------------------------------

    @Transactional(readOnly = true)
    public SpotlightResponse getSpotlight() {
        TopBookResponse topBook = weeklyBookStatsRepository.findFirstByOrderByComputedAtDesc()
                .map(s -> TopBookResponse.builder()
                        .bookId(s.getBookId()).title(s.getTitle()).author(s.getAuthor())
                        .category(s.getCategory()).issueCount(s.getIssueCount())
                        .weekStartDate(s.getWeekStartDate()).build())
                .orElse(null);
        TopStaffResponse topStaff = weeklyStaffStatsRepository.findFirstByOrderByComputedAtDesc()
                .map(s -> TopStaffResponse.builder()
                        .staffId(s.getStaffId()).name(s.getName()).role(s.getRole())
                        .transactionCount(s.getTransactionCount()).weekStartDate(s.getWeekStartDate()).build())
                .orElse(null);
        InventoryHealthStats health = inventoryHealthStatsRepository
                .findFirstByOrderByComputedAtDesc().orElse(null);

        return SpotlightResponse.builder()
                .topBook(topBook)
                .topStaff(topStaff)
                .inventoryHealth(health == null ? null : toHealth(health))
                .computedAt(health == null ? null : health.getComputedAt())
                .build();
    }

    // ---- AN-02 (manager punctuality list) -----------------------------

    @Transactional(readOnly = true)
    public List<PunctualityResponse> getPunctuality() {
        return punctualityStatsRepository.findAll().stream()
                .collect(java.util.stream.Collectors.toMap(
                        com.tcs.lms.analytics.entity.StaffPunctualityStats::getStaffId,
                        s -> s,
                        (a, b) -> a.getComputedAt().isAfter(b.getComputedAt()) ? a : b))
                .values().stream()
                .map(s -> PunctualityResponse.builder()
                        .staffId(s.getStaffId())
                        .totalReturns(s.getTotalReturns())
                        .onTimeReturns(s.getOnTimeReturns())
                        .punctualityScore(s.getPunctualityScore())
                        .build())
                .toList();
    }

    // ---- AN-04 --------------------------------------------------------

    @Transactional(readOnly = true)
    public List<CategoryTrendResponse> getCategoryTrends() {
        LocalDate latest = categoryTrendStatsRepository.findAll().stream()
                .map(com.tcs.lms.analytics.entity.CategoryTrendStats::getPeriodStart)
                .max(Comparator.naturalOrder())
                .orElse(null);
        if (latest == null) {
            return List.of();
        }
        return categoryTrendStatsRepository.findByPeriodStartOrderByIssueCountDesc(latest).stream()
                .map(s -> CategoryTrendResponse.builder()
                        .categoryId(s.getCategoryId()).categoryName(s.getCategoryName())
                        .issueCount(s.getIssueCount())
                        .period(s.getPeriodStart() + " to " + s.getPeriodEnd())
                        .build())
                .toList();
    }

    // ---- AN-05 --------------------------------------------------------

    @Transactional(readOnly = true)
    public FineSummaryResponse getFineSummary(String period) {
        String periodType = (period == null || period.isBlank()) ? "weekly" : period.toLowerCase();
        FineStats s = fineStatsRepository.findFirstByPeriodTypeOrderByComputedAtDesc(periodType)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No fine summary computed yet for period: " + periodType));
        return FineSummaryResponse.builder()
                .totalGenerated(s.getTotalGenerated())
                .totalPaid(s.getTotalPaid())
                .totalCreditOffset(s.getTotalCreditOffset())
                .totalOutstanding(s.getTotalOutstanding())
                .build();
    }

    // ---- AN-07 --------------------------------------------------------

    @Transactional(readOnly = true)
    public List<OverdueTrendResponse> getOverdueTrend() {
        LocalDate cutoff = LocalDate.now().minusDays(30);
        return overdueTrendStatsRepository.findByDateAfterOrderByDateAsc(cutoff).stream()
                .map(s -> OverdueTrendResponse.builder()
                        .date(s.getDate()).overdueCount(s.getOverdueCount()).build())
                .toList();
    }

    // ---- AN-08 --------------------------------------------------------

    @Transactional(readOnly = true)
    public List<StaffActivityResponse> getStaffActivitySummary() {
        LocalDate latestWeek = staffActivitySummaryRepository.findAll().stream()
                .map(com.tcs.lms.analytics.entity.StaffActivitySummary::getWeekOf)
                .max(Comparator.naturalOrder())
                .orElse(null);
        if (latestWeek == null) {
            return List.of();
        }
        return staffActivitySummaryRepository.findByWeekOf(latestWeek).stream()
                .map(s -> StaffActivityResponse.builder()
                        .staffId(s.getStaffId()).name(s.getName())
                        .issuesProcessed(s.getIssuesProcessed()).returnsProcessed(s.getReturnsProcessed())
                        .finesCollected(s.getFinesCollected()).creditsApplied(s.getCreditsApplied())
                        .weekOf(s.getWeekOf())
                        .build())
                .toList();
    }

    private InventoryHealthResponse toHealth(InventoryHealthStats s) {
        return InventoryHealthResponse.builder()
                .healthScore(s.getHealthScore())
                .available(s.getAvailable()).issued(s.getIssued())
                .damaged(s.getDamaged()).lost(s.getLost())
                .computedAt(s.getComputedAt())
                .build();
    }
}
