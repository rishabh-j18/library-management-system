package com.tcs.lms.usermanagement.service;

import com.tcs.lms.usermanagement.dto.CreateUserRequest;
import com.tcs.lms.usermanagement.dto.CredentialResponse;
import com.tcs.lms.usermanagement.dto.StaffSummaryResponse;
import com.tcs.lms.usermanagement.dto.UpdateUserRequest;
import com.tcs.lms.usermanagement.dto.UserResponse;
import com.tcs.lms.usermanagement.entity.StaffRole;
import com.tcs.lms.usermanagement.entity.User;
import com.tcs.lms.usermanagement.entity.UserRole;
import com.tcs.lms.usermanagement.entity.UserStatus;
import com.tcs.lms.usermanagement.exception.BusinessRuleException;
import com.tcs.lms.usermanagement.exception.DuplicateEmailException;
import com.tcs.lms.usermanagement.exception.InvalidRoleException;
import com.tcs.lms.usermanagement.exception.ResourceNotFoundException;
import com.tcs.lms.usermanagement.mapper.UserMapper;
import com.tcs.lms.usermanagement.repository.UserRepository;
import com.tcs.lms.usermanagement.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Business logic for staff user management (spec USR-01 to USR-11).
 *
 * <p>Owns: profile CRUD, role assignment, status lifecycle, soft delete, and the
 * internal credential/summary projections used by Auth and Analytics.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final IssuanceGuard issuanceGuard;

    // =====================================================================
    // USR-01 - Create Staff User
    // =====================================================================

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        // Email must be unique across all (non-deleted) users.
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email already registered");
        }

        Set<StaffRole> roles = parseRoles(request.getRoles());

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(emptyToNull(request.getPhone()))
                .address(request.getAddress())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .status(UserStatus.ACTIVE)
                .build();
        User saved = userRepository.save(user);

        persistRoles(saved.getId(), roles);

        log.info("Created user id={} email={} roles={}", saved.getId(), saved.getEmail(), roles);
        return userMapper.toUserResponse(saved, roles);
    }

    // =====================================================================
    // USR-02 - Get All Users (paginated, optional filters)
    // =====================================================================

    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(String role, String status, Pageable pageable) {
        UserStatus statusFilter = status == null ? null : parseStatus(status);
        StaffRole roleFilter = role == null ? null : parseRole(role);

        Page<User> page;
        if (roleFilter != null) {
            // Role filter: resolve matching user ids from the junction table,
            // then page over those users (optionally also constrained by status).
            Set<Long> roleUserIds = userRoleRepository.findUserIdsByRole(roleFilter);
            List<User> matched = userRepository.findAllById(roleUserIds).stream()
                    .filter(u -> statusFilter == null || u.getStatus() == statusFilter)
                    .toList();
            int from = (int) Math.min((long) pageable.getOffset(), matched.size());
            int to = Math.min(from + pageable.getPageSize(), matched.size());
            List<UserResponse> slice = matched.subList(from, to).stream()
                    .map(u -> userMapper.toUserResponse(u, rolesOf(u.getId())))
                    .toList();
            return new PageImpl<>(slice, pageable, matched.size());
        }

        if (statusFilter != null) {
            page = userRepository.findByStatus(statusFilter, pageable);
        } else {
            page = userRepository.findAll(pageable);
        }
        return page.map(u -> userMapper.toUserResponse(u, rolesOf(u.getId())));
    }

    // =====================================================================
    // USR-03 - Get User by ID
    // =====================================================================

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        User user = requireUser(userId);
        return userMapper.toUserResponse(user, rolesOf(userId));
    }

    /** Internal: credential lookup by email for the Auth Service (spec AUTH-01). */
    @Transactional(readOnly = true)
    public CredentialResponse getCredentialByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return userMapper.toCredentialResponse(user, rolesOf(user.getId()));
    }

    /** Internal: credential lookup by id for the Auth Service (refresh/reset). */
    @Transactional(readOnly = true)
    public CredentialResponse getCredentialById(Long userId) {
        User user = requireUser(userId);
        return userMapper.toCredentialResponse(user, rolesOf(userId));
    }

    // =====================================================================
    // USR-04 - Update User (profile only)
    // =====================================================================

    @Transactional
    public UserResponse updateUser(Long userId, UpdateUserRequest request) {
        User user = requireUser(userId);

        // Email uniqueness re-checked: allowed only if unchanged or free.
        if (!user.getEmail().equalsIgnoreCase(request.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email taken by another user");
        }

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(emptyToNull(request.getPhone()));
        user.setAddress(request.getAddress());
        User saved = userRepository.save(user);

        log.info("Updated user id={}", userId);
        return userMapper.toUserResponse(saved, rolesOf(userId));
    }

    // =====================================================================
    // USR-05 - Delete User (Soft Delete)
    // =====================================================================

    @Transactional
    public void softDeleteUser(Long userId) {
        User user = requireUser(userId);

        // Blocked if the user currently has books issued under their staffId.
        if (issuanceGuard.hasActiveIssues(String.valueOf(userId))) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "User has active issue records");
        }

        user.setDeletedAt(Instant.now());
        userRepository.save(user);
        log.info("Soft-deleted user id={}", userId);
    }

    // =====================================================================
    // USR-06/07/08 - Status Control
    // =====================================================================

    @Transactional
    public UserResponse setStatus(Long userId, UserStatus status) {
        User user = requireUser(userId);
        user.setStatus(status);
        User saved = userRepository.save(user);
        log.info("Set status of user id={} to {}", userId, status);
        return userMapper.toUserResponse(saved, rolesOf(userId));
    }

    // =====================================================================
    // USR-09 - Assign Role (idempotent)
    // =====================================================================

    @Transactional
    public UserResponse assignRole(Long userId, String roleName) {
        User user = requireUser(userId);
        StaffRole role = parseRole(roleName);

        // Idempotent: assigning an already-held role is a no-op (no duplicate).
        if (!userRoleRepository.existsByUserIdAndRole(userId, role)) {
            userRoleRepository.save(UserRole.builder().userId(userId).role(role).build());
            log.info("Assigned role {} to user id={}", role, userId);
        }
        return userMapper.toUserResponse(user, rolesOf(userId));
    }

    // =====================================================================
    // USR-10 - Remove Role (idempotent, last-role protected)
    // =====================================================================

    @Transactional
    public UserResponse removeRole(Long userId, String roleName) {
        User user = requireUser(userId);
        StaffRole role = parseRole(roleName);

        if (userRoleRepository.existsByUserIdAndRole(userId, role)) {
            // Cannot remove the user's last role.
            if (userRoleRepository.countByUserId(userId) <= 1) {
                throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                        "User must retain at least one role");
            }
            userRoleRepository.deleteByUserIdAndRole(userId, role);
            log.info("Removed role {} from user id={}", role, userId);
        }
        // Removing a role not held is idempotent (no error).
        return userMapper.toUserResponse(user, rolesOf(userId));
    }

    // =====================================================================
    // USR-11 - Active Staff Summary (internal, for Analytics)
    // =====================================================================

    @Transactional(readOnly = true)
    public List<StaffSummaryResponse> getActiveSummary() {
        return userRepository.findByStatus(UserStatus.ACTIVE, Pageable.unpaged())
                .map(u -> userMapper.toStaffSummary(u, rolesOf(u.getId())))
                .getContent();
    }

    // =====================================================================
    // Internal: persist new password hash (called by Auth, spec 4.2)
    // =====================================================================

    @Transactional
    public void updatePasswordHash(Long userId, String passwordHash) {
        User user = requireUser(userId);
        user.setPasswordHash(passwordHash);
        userRepository.save(user);
        log.info("Updated password hash for user id={}", userId);
    }

    // =====================================================================
    // Helpers
    // =====================================================================

    private User requireUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Set<StaffRole> rolesOf(Long userId) {
        return userRoleRepository.findByUserId(userId).stream()
                .map(UserRole::getRole)
                .collect(Collectors.toCollection(HashSet::new));
    }

    private void persistRoles(Long userId, Set<StaffRole> roles) {
        for (StaffRole role : roles) {
            if (!userRoleRepository.existsByUserIdAndRole(userId, role)) {
                userRoleRepository.save(UserRole.builder().userId(userId).role(role).build());
            }
        }
    }

    private Set<StaffRole> parseRoles(Set<String> roleNames) {
        if (roleNames == null || roleNames.isEmpty()) {
            throw new InvalidRoleException("At least one role is required");
        }
        return roleNames.stream().map(this::parseRole).collect(Collectors.toCollection(HashSet::new));
    }

    private StaffRole parseRole(String roleName) {
        try {
            return StaffRole.valueOf(roleName.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidRoleException(
                    "Role must be one of: ADMIN, LIBRARIAN, MANAGER (got '" + roleName + "')");
        }
    }

    private UserStatus parseStatus(String statusName) {
        try {
            return UserStatus.valueOf(statusName.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                    "Status must be one of: ACTIVE, INACTIVE, SUSPENDED (got '" + statusName + "')");
        }
    }

    private String emptyToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}
