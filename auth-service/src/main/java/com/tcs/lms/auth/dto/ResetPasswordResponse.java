package com.tcs.lms.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Response for POST /api/auth/reset-password (spec AUTH-06).
 * Since there is no email system, the reset token is returned to the Admin
 * to communicate to the staff member manually.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResetPasswordResponse {
    private String resetToken;
    private Instant expiresAt;
}
