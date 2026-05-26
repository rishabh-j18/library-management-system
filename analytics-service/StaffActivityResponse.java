package com.tcs.lms.analytics.dto.response;

import lombok.*;

import java.time.LocalDate;

/** Per-staff weekly activity (spec AN-08). */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class StaffActivityResponse {
    private String staffId;
    private String name;
    private Integer issuesProcessed;
    private Integer returnsProcessed;
    private Double finesCollected;
    private Double creditsApplied;
    private LocalDate weekOf;
}
