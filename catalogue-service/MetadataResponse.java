package com.tcs.lms.catalogue.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MetadataResponse {
    private Long id;
    private Long bookId;
    private String language;
    private Integer pageCount;
    private Double price;
    private Double rating;
    private String publisher;
}
