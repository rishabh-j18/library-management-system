package com.tcs.lms.catalogue.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * Aggregated book representation (spec CAT-01 / Glossary "BookResponseDTO"):
 * book fields + category + metadata + authors + inventory + copies count.
 *
 * <p>This is the single rich response the Book Module returns by coordinating
 * across the other five modules (spec D-03).</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookResponseDTO {

    // Core book fields
    private Long id;
    private String title;
    private String isbn;
    private Instant createdAt;
    private Instant updatedAt;

    // Category
    private CategoryResponse category;

    // Metadata (authoritative source for language/pageCount/price/rating/publisher)
    private MetadataResponse metadata;

    // Authors
    private List<AuthorResponse> authors;

    // Inventory aggregate counts
    private InventoryResponse inventory;

    // Convenience count of (non-deleted) physical copies
    private Integer copiesCount;
}
