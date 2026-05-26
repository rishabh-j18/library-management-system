package com.tcs.lms.issuance.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Request body for POST /api/issue/{id}/apply-credits (spec ISS-03): {creditsToApply}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplyCreditsRequest {

    @NotNull(message = "creditsToApply is required")
    @Positive(message = "creditsToApply must be positive")
    private Double creditsToApply;
}
