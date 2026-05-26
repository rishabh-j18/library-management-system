package com.tcs.lms.catalogue.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Lightweight existence response for GET /api/books/exists/{id} (spec CAT-01). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExistsResponse {
    private boolean exists;
}
