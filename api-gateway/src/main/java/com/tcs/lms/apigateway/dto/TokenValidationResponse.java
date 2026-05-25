package com.tcs.lms.apigateway.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response body returned by the Auth Service token-validation endpoint
 * ({@code GET /api/auth/validate}, spec AUTH-03).
 *
 * <p>On a valid token the Auth Service returns the resolved identity, which the
 * Gateway then forwards downstream as {@code X-Staff-Id} / {@code X-Staff-Role}.
 * Unknown JSON fields are ignored so the contract can evolve additively without
 * breaking the Gateway.</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TokenValidationResponse {

    /** The authenticated staff member's unique identifier. */
    private String staffId;

    /** The staff member's role: ADMIN, LIBRARIAN, or MANAGER. */
    private String role;
}
