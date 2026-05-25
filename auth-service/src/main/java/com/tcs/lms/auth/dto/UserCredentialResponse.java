package com.tcs.lms.auth.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * Projection of a staff user as returned by the User Management Service's
 * <strong>internal</strong> route {@code GET /api/users/by-email/{email}}
 * (spec USR-03).
 *
 * <p>Unlike the public user endpoints, this internal route MUST include the
 * {@code passwordHash} and {@code status} so the Auth Service can verify
 * credentials and enforce the ACTIVE/INACTIVE/SUSPENDED rules (spec AUTH-01).
 * Unknown fields are ignored so the User Management contract can evolve
 * without breaking Auth.</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserCredentialResponse {

    private String id;
    private String name;
    private String email;

    /** BCrypt hash, required for password comparison. */
    private String passwordHash;

    /** ACTIVE | INACTIVE | SUSPENDED (spec Section 2.2). */
    private String status;

    /** One or more of ADMIN, LIBRARIAN, MANAGER. */
    private Set<String> roles;

    /** Soft-delete marker; non-null means the user is deleted (treated as not found). */
    private String deletedAt;
}
