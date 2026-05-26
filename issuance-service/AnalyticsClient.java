package com.tcs.lms.issuance.client;

import com.tcs.lms.issuance.dto.request.DeductCreditsRequest;
import com.tcs.lms.issuance.dto.response.CreditBalanceDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Declarative client for the Analytics Service over {@code lb://analytics-service}
 * (spec Section 7 / AN-02). Used to check available staff credits on return and
 * deduct them when a Librarian applies credits.
 */
@FeignClient(name = "analytics-service")
public interface AnalyticsClient {

    /** Current credit balance + punctuality for a staff member (spec AN-02). */
    @GetMapping("/api/analytics/credits/{staffId}")
    CreditBalanceDto getCredits(@PathVariable("staffId") String staffId);

    /** Deduct credits after a Librarian confirms credit application (spec AN-02 / ISS-03). */
    @PostMapping("/api/analytics/credits/{staffId}/deduct")
    CreditBalanceDto deductCredits(@PathVariable("staffId") String staffId,
                                   @RequestBody DeductCreditsRequest request);
}
