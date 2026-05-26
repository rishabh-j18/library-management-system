package com.tcs.lms.usermanagement.mapper;

import com.tcs.lms.usermanagement.dto.CredentialResponse;
import com.tcs.lms.usermanagement.dto.StaffSummaryResponse;
import com.tcs.lms.usermanagement.dto.UserResponse;
import com.tcs.lms.usermanagement.entity.StaffRole;
import com.tcs.lms.usermanagement.entity.User;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Maps {@link User} entities (plus their resolved roles) into response DTOs.
 *
 * <p>The two projections are deliberately separated so the password hash can
 * only ever leak through the explicit internal {@link #toCredentialResponse}
 * path &mdash; the public {@link #toUserResponse} never touches it.</p>
 */
@Component
public class UserMapper {

    /** Public projection &mdash; never includes the password hash. */
    public UserResponse toUserResponse(User user, Set<StaffRole> roles) {
        return UserResponse.builder()
                .id(String.valueOf(user.getId()))
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .address(user.getAddress())
                .status(user.getStatus().name())
                .roles(toRoleNames(roles))
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    /** Internal projection for Auth &mdash; includes hash + status. */
    public CredentialResponse toCredentialResponse(User user, Set<StaffRole> roles) {
        return CredentialResponse.builder()
                .id(String.valueOf(user.getId()))
                .name(user.getName())
                .email(user.getEmail())
                .passwordHash(user.getPasswordHash())
                .status(user.getStatus().name())
                .roles(toRoleNames(roles))
                .deletedAt(user.getDeletedAt() == null ? null : user.getDeletedAt().toString())
                .build();
    }

    /** Internal summary for Analytics enrichment (spec USR-11). */
    public StaffSummaryResponse toStaffSummary(User user, Set<StaffRole> roles) {
        return StaffSummaryResponse.builder()
                .staffId(String.valueOf(user.getId()))
                .name(user.getName())
                .roles(toRoleNames(roles))
                .status(user.getStatus().name())
                .build();
    }

    private Set<String> toRoleNames(Set<StaffRole> roles) {
        if (roles == null) {
            return Set.of();
        }
        return roles.stream().map(Enum::name).collect(Collectors.toSet());
    }
}
