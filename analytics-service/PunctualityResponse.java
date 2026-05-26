package com.tcs.lms.analytics.dto.response;

import lombok.*;

/** Per-staff punctuality score (spec AN-02, MANAGER view). */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PunctualityResponse {
    private String staffId;
    private Integer totalReturns;
    private Integer onTimeReturns;
    private Double punctualityScore;
}
