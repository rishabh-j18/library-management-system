package com.tcs.lms.analytics.controller;

import com.tcs.lms.analytics.dto.request.DeductCreditsRequest;
import com.tcs.lms.analytics.dto.response.CategoryTrendResponse;
import com.tcs.lms.analytics.dto.response.CreditBalanceResponse;
import com.tcs.lms.analytics.dto.response.FineSummaryResponse;
import com.tcs.lms.analytics.dto.response.InventoryHealthResponse;
import com.tcs.lms.analytics.dto.response.MessageResponse;
import com.tcs.lms.analytics.dto.response.OverdueTrendResponse;
import com.tcs.lms.analytics.dto.response.PunctualityResponse;
import com.tcs.lms.analytics.dto.response.SpotlightResponse;
import com.tcs.lms.analytics.dto.response.StaffActivityResponse;
import com.tcs.lms.analytics.dto.response.TopBookResponse;
import com.tcs.lms.analytics.dto.response.TopStaffResponse;
import com.tcs.lms.analytics.service.AnalyticsComputeService;
import com.tcs.lms.analytics.service.AnalyticsQueryService;
import com.tcs.lms.analytics.service.CreditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Analytics read + credits endpoints (spec AN-01 to AN-10). All read endpoints
 * serve from the pre-computed analytics-db only (spec D-08).
 */
@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Spotlight, credits, punctuality, and trend reports (batch-computed nightly)")
public class AnalyticsController {

    private final AnalyticsQueryService queryService;
    private final CreditService creditService;
    private final AnalyticsComputeService computeService;

    // ---- AN-09: aggregated spotlight (single call for the widget) -----

    @GetMapping("/spotlight")
    @Operation(summary = "Spotlight (aggregated)", description = "Top book + top staff + inventory health in one payload (AN-09).")
    public ResponseEntity<SpotlightResponse> spotlight() {
        return ResponseEntity.ok(queryService.getSpotlight());
    }

    // ---- AN-01: top book ----------------------------------------------

    @GetMapping("/spotlight/book")
    @Operation(summary = "Most active book of the week (AN-01)")
    public ResponseEntity<TopBookResponse> topBook() {
        return ResponseEntity.ok(queryService.getTopBook());
    }

    // ---- AN-03: top staff ---------------------------------------------

    @GetMapping("/spotlight/staff")
    @Operation(summary = "Top performing staff of the week (AN-03)")
    public ResponseEntity<TopStaffResponse> topStaff() {
        return ResponseEntity.ok(queryService.getTopStaff());
    }

    // ---- AN-06: inventory health --------------------------------------

    @GetMapping("/inventory-health")
    @Operation(summary = "Inventory health score (AN-06)")
    public ResponseEntity<InventoryHealthResponse> inventoryHealth() {
        return ResponseEntity.ok(queryService.getInventoryHealth());
    }

    // ---- AN-02: credits (called by Issuance) --------------------------

    @GetMapping("/credits/{staffId}")
    @Operation(summary = "Get staff credit balance (AN-02)", description = "Returns {staffId, creditBalance, punctualityScore}. Called by the Issuance Service.")
    public ResponseEntity<CreditBalanceResponse> getCredits(@PathVariable String staffId) {
        return ResponseEntity.ok(creditService.getCredits(staffId));
    }

    @PostMapping("/credits/{staffId}/deduct")
    @Operation(summary = "Deduct staff credits (AN-02)", description = "Deducts {amount} credits. Called by the Issuance Service on credit application.")
    public ResponseEntity<CreditBalanceResponse> deductCredits(
            @PathVariable String staffId,
            @Valid @RequestBody DeductCreditsRequest request) {
        return ResponseEntity.ok(creditService.deductCredits(staffId, request.getAmount()));
    }

    // ---- AN-02: punctuality (MANAGER list) ----------------------------

    @GetMapping("/punctuality")
    @Operation(summary = "Staff punctuality scores (AN-02)", description = "Latest computed punctuality per staff (MANAGER view).")
    public ResponseEntity<List<PunctualityResponse>> punctuality() {
        return ResponseEntity.ok(queryService.getPunctuality());
    }

    // ---- AN-04: category trends ---------------------------------------

    @GetMapping("/trends/categories")
    @Operation(summary = "Category issue trends (AN-04)")
    public ResponseEntity<List<CategoryTrendResponse>> categoryTrends() {
        return ResponseEntity.ok(queryService.getCategoryTrends());
    }

    // ---- AN-05: fine summary ------------------------------------------

    @GetMapping("/fines/summary")
    @Operation(summary = "Fine collection summary (AN-05)", description = "Optional ?period=weekly|monthly (default weekly).")
    public ResponseEntity<FineSummaryResponse> fineSummary(
            @RequestParam(required = false) String period) {
        return ResponseEntity.ok(queryService.getFineSummary(period));
    }

    // ---- AN-07: overdue trend -----------------------------------------

    @GetMapping("/trends/overdue")
    @Operation(summary = "Overdue trend over last 30 days (AN-07)")
    public ResponseEntity<List<OverdueTrendResponse>> overdueTrend() {
        return ResponseEntity.ok(queryService.getOverdueTrend());
    }

    // ---- AN-08: staff activity summary --------------------------------

    @GetMapping("/staff-activity")
    @Operation(summary = "Per-staff weekly activity (AN-08)")
    public ResponseEntity<List<StaffActivityResponse>> staffActivity() {
        return ResponseEntity.ok(queryService.getStaffActivitySummary());
    }

    // ---- AN-10: manual batch trigger (Admin/Manager) ------------------

    @PostMapping("/run")
    @Operation(summary = "Trigger nightly analytics now (AN-10)", description = "Runs the full batch immediately; useful for demos and after data fixes.")
    public ResponseEntity<MessageResponse> runNow() {
        computeService.runNightlyAnalytics();
        return ResponseEntity.ok(new MessageResponse("Analytics batch executed"));
    }
}
