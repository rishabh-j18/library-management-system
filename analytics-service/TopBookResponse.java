package com.tcs.lms.analytics.dto.response;

import lombok.*;

import java.time.LocalDate;

/** Most active book of week (spec AN-01). */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TopBookResponse {
    private Long bookId;
    private String title;
    private String author;
    private String category;
    private Integer issueCount;
    private LocalDate weekStartDate;
}
