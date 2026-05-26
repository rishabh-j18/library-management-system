package com.tcs.lms.usermanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Set;

/**
 * Public user representation returned by the admin endpoints.
 * Per spec USR-01/03, the passwordHash is NEVER included here.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private String id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private String status;
    private Set<String> roles;
    private Instant createdAt;
    private Instant updatedAt;
}
