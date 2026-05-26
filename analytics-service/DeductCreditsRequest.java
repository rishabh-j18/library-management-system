package com.tcs.lms.analytics.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

/**
 * Inbound body for POST /api/analytics/credits/{staffId}/deduct (spec AN-02).
 * MUST match the Issuance Service's DeductCreditsRequest: {amount}.
 */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DeductCreditsRequest {
    @NotNull(message = "amount is required")
    @Positive(message = "amount must be positive")
    private Double amount;
}
