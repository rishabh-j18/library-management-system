package com.tcs.lms.issuance.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Outbound body for Analytics POST /api/analytics/credits/{staffId}/deduct (spec AN-02). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeductCreditsRequest {
    private Double amount;
}
