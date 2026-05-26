package com.tcs.lms.catalogue.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Request body for author module (spec CAT-06): {authorName, bookId}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthorRequest {

    @NotBlank(message = "authorName is required")
    private String authorName;

    /** Optional: when provided, links the new author to this book via BookAuthors. */
    private Long bookId;
}
