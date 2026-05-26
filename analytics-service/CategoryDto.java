package com.tcs.lms.analytics.dto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

/** Projection of the Catalogue Service's CategoryResponse (spec CAT-05). */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CategoryDto {
    private Long id;
    private String categoryName;
}
