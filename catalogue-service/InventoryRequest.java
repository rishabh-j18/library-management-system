package com.tcs.lms.catalogue.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Request body for inventory create / manual override (spec CAT-03). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryRequest {

    @NotNull(message = "bookId is required")
    private Long bookId;

    @Min(value = 0, message = "totalCopies must be >= 0")
    private Integer totalCopies;
    @Min(value = 0, message = "availableCopies must be >= 0")
    private Integer availableCopies;
    @Min(value = 0, message = "issuedCopies must be >= 0")
    private Integer issuedCopies;
    @Min(value = 0, message = "lostCopies must be >= 0")
    private Integer lostCopies;
    @Min(value = 0, message = "damagedCopies must be >= 0")
    private Integer damagedCopies;
}
