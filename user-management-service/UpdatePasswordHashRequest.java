package com.tcs.lms.usermanagement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * INTERNAL body for PUT /api/users/{userId}/password-hash.
 * Auth computes the bcrypt hash (it owns hashing) and User Management stores it
 * (it owns the hash column). Matches the Auth Service's outbound DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePasswordHashRequest {

    @NotBlank(message = "passwordHash is required")
    private String passwordHash;
}
