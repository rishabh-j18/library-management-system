package com.tcs.lms.usermanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * INTERNAL credential projection returned by GET /api/users/by-email/{email}
 * and GET /api/admin/users/{userId} when called by the Auth Service.
 *
 * <p>This is the contract the Auth Service's UserCredentialResponse deserialises.
 * Unlike the public UserResponse, it INCLUDES passwordHash and status so Auth can
 * verify credentials and enforce ACTIVE/INACTIVE/SUSPENDED (spec AUTH-01).</p>
 *
 * <p>Note: this projection is only ever returned from the internal by-email
 * route. The public admin GET endpoints return UserResponse (no hash).</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CredentialResponse {
    private String id;
    private String name;
    private String email;
    private String passwordHash;
    private String status;
    private Set<String> roles;
    private String deletedAt;
}
