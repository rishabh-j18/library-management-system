package com.tcs.lms.analytics.dto.response;

import lombok.*;

/**
 * Credit balance response (spec AN-02). This shape MUST match the Issuance
 * Service's CreditBalanceDto: {staffId, creditBalance, punctualityScore}.
 * Returned by GET /api/analytics/credits/{staffId} and the deduct endpoint.
 */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreditBalanceResponse {
    private String staffId;
    private Double creditBalance;
    private Double punctualityScore;
}
