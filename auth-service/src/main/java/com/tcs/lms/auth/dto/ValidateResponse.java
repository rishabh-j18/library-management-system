package com.tcs.lms.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response for GET /api/auth/validate (spec AUTH-03): {staffId, role}.
 * This shape MUST stay in sync with the Gateway's TokenValidationResponse,
 * which deserialises exactly these two fields to build the forwarded
 * X-Staff-Id / X-Staff-Role headers.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidateResponse {
    private String staffId;
    private String role;
}
