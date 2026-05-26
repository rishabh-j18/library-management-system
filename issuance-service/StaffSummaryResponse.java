package com.tcs.lms.issuance.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Per-staff transaction summary (spec ISS-12 staff-summary), consumed by the
 * Analytics Service for top-staff and activity aggregation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StaffSummaryResponse {
    private String staffId;
    private long issuesProcessed;
    private long returnsProcessed;
    private long transactionCount;
    private double finesCollected;
}
