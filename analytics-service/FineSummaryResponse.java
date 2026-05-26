package com.tcs.lms.analytics.dto.response;

import lombok.*;

/** Fine collection summary (spec AN-05). */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class FineSummaryResponse {
    private Double totalGenerated;
    private Double totalPaid;
    private Double totalCreditOffset;
    private Double totalOutstanding;
}
