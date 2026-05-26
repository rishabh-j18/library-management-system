package com.tcs.lms.issuance.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Projection of the Catalogue Service's CopyResponse (only the fields Issuance
 * needs). Unknown fields ignored so the Catalogue contract can evolve.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CopyDto {
    private Long id;
    private Long bookId;
    private String rackNo;
    private String status;   // AVAILABLE | ISSUED | LOST | DAMAGED
}
