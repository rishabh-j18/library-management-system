package com.tcs.lms.issuance.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Request body for POST /api/issue (spec ISS-01): {copyId}. staffId comes from X-Staff-Id. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IssueBookRequest {

    @NotNull(message = "copyId is required")
    private Long copyId;
}
