package com.tcs.lms.analytics.dto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

/** Projection of the Issuance Service's staff-summary response (spec ISS-12). */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class StaffTxnSummaryDto {
    private String staffId;
    private long issuesProcessed;
    private long returnsProcessed;
    private long transactionCount;
    private double finesCollected;
}
