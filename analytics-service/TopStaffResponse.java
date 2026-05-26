package com.tcs.lms.analytics.dto.response;

import lombok.*;

import java.time.LocalDate;

/** Top performing staff of week (spec AN-03). */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TopStaffResponse {
    private String staffId;
    private String name;
    private String role;
    private Integer transactionCount;
    private LocalDate weekStartDate;
}
