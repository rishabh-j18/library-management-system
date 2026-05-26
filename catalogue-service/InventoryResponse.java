package com.tcs.lms.catalogue.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryResponse {
    private Long id;
    private Long bookId;
    private Integer totalCopies;
    private Integer availableCopies;
    private Integer issuedCopies;
    private Integer lostCopies;
    private Integer damagedCopies;
    private Instant updatedAt;
}
