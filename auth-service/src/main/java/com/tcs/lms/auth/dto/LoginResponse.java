package com.tcs.lms.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Set;

/**
 * Response for POST /api/auth/login (spec AUTH-01 step 5):
 * {accessToken, refreshToken, role, staffId, expiresAt}.
 * 'roles' (plural) is also included since a user may hold multiple roles;
 * 'role' carries the primary/effective role for backward compatibility.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String accessToken;
    private String refreshToken;
    private String role;
    private Set<String> roles;
    private String staffId;
    private Instant expiresAt;
}
