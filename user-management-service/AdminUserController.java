package com.tcs.lms.usermanagement.controller;

import com.tcs.lms.usermanagement.dto.CreateUserRequest;
import com.tcs.lms.usermanagement.dto.MessageResponse;
import com.tcs.lms.usermanagement.dto.RoleRequest;
import com.tcs.lms.usermanagement.dto.UpdateUserRequest;
import com.tcs.lms.usermanagement.dto.UserResponse;
import com.tcs.lms.usermanagement.entity.UserStatus;
import com.tcs.lms.usermanagement.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Admin-facing staff user management (spec USR-01 to USR-10).
 *
 * <p>All routes are under {@code /api/admin/users} and are reached through the
 * API Gateway, which enforces the ADMIN role (NFR-01) before forwarding.</p>
 */
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@Tag(name = "User Management (Admin)", description = "Staff CRUD, role assignment, and status control")
public class AdminUserController {

    private final UserService userService;

    // ---- USR-01 --------------------------------------------------------

    @PostMapping
    @Operation(summary = "Create staff user", description = "Create a staff user with profile, roles, and an initial ACTIVE status.")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(request));
    }

    // ---- USR-02 --------------------------------------------------------

    @GetMapping
    @Operation(summary = "List users", description = "Paginated list of users (soft-deleted excluded). Optional role/status filters.")
    public ResponseEntity<Page<UserResponse>> getAllUsers(
            @RequestParam(value = "role", required = false) String role,
            @RequestParam(value = "status", required = false) String status,
            Pageable pageable) {
        return ResponseEntity.ok(userService.getAllUsers(role, status, pageable));
    }

    // ---- USR-03 --------------------------------------------------------

    @GetMapping("/{userId}")
    @Operation(summary = "Get user by ID", description = "Returns user details (never the password hash).")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getUserById(userId));
    }

    // ---- USR-04 --------------------------------------------------------

    @PutMapping("/{userId}")
    @Operation(summary = "Update user", description = "Update profile fields only (not password or roles).")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(userService.updateUser(userId, request));
    }

    // ---- USR-05 --------------------------------------------------------

    @DeleteMapping("/{userId}")
    @Operation(summary = "Soft delete user", description = "Sets deletedAt; blocked if the user has active issue records.")
    public ResponseEntity<MessageResponse> deleteUser(@PathVariable Long userId) {
        userService.softDeleteUser(userId);
        return ResponseEntity.ok(new MessageResponse("User successfully deleted"));
    }

    // ---- USR-06 --------------------------------------------------------

    @PatchMapping("/{userId}/status/activate")
    @Operation(summary = "Activate user", description = "Sets status = ACTIVE.")
    public ResponseEntity<UserResponse> activate(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.setStatus(userId, UserStatus.ACTIVE));
    }

    // ---- USR-07 --------------------------------------------------------

    @PatchMapping("/{userId}/status/deactivate")
    @Operation(summary = "Deactivate user", description = "Sets status = INACTIVE.")
    public ResponseEntity<UserResponse> deactivate(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.setStatus(userId, UserStatus.INACTIVE));
    }

    // ---- USR-08 --------------------------------------------------------

    @PatchMapping("/{userId}/status/suspend")
    @Operation(summary = "Suspend user", description = "Sets status = SUSPENDED (stricter than INACTIVE).")
    public ResponseEntity<UserResponse> suspend(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.setStatus(userId, UserStatus.SUSPENDED));
    }

    // ---- USR-09 --------------------------------------------------------

    @PostMapping("/{userId}/roles")
    @Operation(summary = "Assign role", description = "Assign a role (idempotent). Returns the updated user.")
    public ResponseEntity<UserResponse> assignRole(
            @PathVariable Long userId,
            @Valid @RequestBody RoleRequest request) {
        return ResponseEntity.ok(userService.assignRole(userId, request.getRole()));
    }

    // ---- USR-10 --------------------------------------------------------

    @DeleteMapping("/{userId}/roles")
    @Operation(summary = "Remove role", description = "Remove a role (idempotent). Cannot remove the user's last role.")
    public ResponseEntity<UserResponse> removeRole(
            @PathVariable Long userId,
            @Valid @RequestBody RoleRequest request) {
        return ResponseEntity.ok(userService.removeRole(userId, request.getRole()));
    }
}
