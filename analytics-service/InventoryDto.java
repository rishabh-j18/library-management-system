package com.tcs.lms.analytics.dto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

/** Projection of the Catalogue Service's InventoryResponse (spec CAT-03). */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class InventoryDto {
    private Long id;
    private Long bookId;
    private Integer totalCopies;
    private Integer availableCopies;
    private Integer issuedCopies;
    private Integer lostCopies;
    private Integer damagedCopies;
}
