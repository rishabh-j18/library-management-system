package com.tcs.lms.catalogue.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request body for copy create/update (spec CAT-04).
 * For update, id + status (and/or rackNo) are supplied. status is a string and
 * validated against CopyStatus in the service to give a clean 400 on bad values.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CopyRequest {

    private Long id;

    @NotNull(message = "bookId is required")
    private Long bookId;

    private String rackNo;

    /** AVAILABLE | ISSUED | LOST | DAMAGED. */
    private String status;
}
