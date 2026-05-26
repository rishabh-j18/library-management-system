package com.tcs.lms.analytics.dto.response;

import lombok.*;

/** Category trend entry (spec AN-04). */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CategoryTrendResponse {
    private Long categoryId;
    private String categoryName;
    private Integer issueCount;
    private String period;
}
