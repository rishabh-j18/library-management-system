package com.tcs.lms.issuance.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Request body for POST /api/issue/return (spec ISS-02): {copyId}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReturnBookRequest {

    @NotNull(message = "copyId is required")
    private Long copyId;
}
