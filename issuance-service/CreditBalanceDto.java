package com.tcs.lms.issuance.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Projection of the Analytics Service's credit-balance response (spec AN-02):
 * {staffId, creditBalance, punctualityScore}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreditBalanceDto {
    private String staffId;
    private Double creditBalance;
    private Double punctualityScore;
}
