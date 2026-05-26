package com.tcs.lms.analytics.dto.response;

import lombok.*;

import java.time.LocalDate;

/** Daily overdue trend point (spec AN-07). */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class OverdueTrendResponse {
    private LocalDate date;
    private Integer overdueCount;
}
