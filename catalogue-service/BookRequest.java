package com.tcs.lms.catalogue.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request body for POST/PUT /api/books (spec CAT-01).
 * Title, ISBN required. Creating a book cascades to metadata creation, category
 * resolution, author creation, and inventory initialisation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "ISBN is required")
    private String isbn;

    // Category by name (resolved/created) — spec: "category resolution".
    private String categoryName;

    // Author names — at least one expected per spec ("author required").
    private List<String> authorNames;

    // Metadata fields (the authoritative source for these).
    private String language;
    @Min(value = 0, message = "pageCount must be >= 0")
    private Integer pageCount;
    @Min(value = 0, message = "price must be >= 0")
    private Double price;
    private Double rating;
    private String publisher;
}
