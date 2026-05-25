package com.tcs.lms.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Body for the internal {@code PUT /api/users/{userId}/password-hash} call.
 * Carries an already-bcrypt-hashed password computed by the Auth Service, since
 * User Management is the owner of the stored hash (spec Section 4.2).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePasswordHashRequest {
    private String passwordHash;
}
