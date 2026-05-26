package com.tcs.lms.catalogue.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Request body for metadata module (spec CAT-02): {language, pageCount, price, rating, publisher}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MetadataRequest {

    @NotNull(message = "bookId is required")
    private Long bookId;

    private String language;
    @Min(value = 0, message = "pageCount must be >= 0")
    private Integer pageCount;
    @Min(value = 0, message = "price must be >= 0")
    private Double price;
    private Double rating;
    private String publisher;
}
