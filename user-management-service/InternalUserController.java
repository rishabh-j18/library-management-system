package com.tcs.lms.usermanagement.controller;

import com.tcs.lms.usermanagement.dto.CredentialResponse;
import com.tcs.lms.usermanagement.dto.MessageResponse;
import com.tcs.lms.usermanagement.dto.StaffSummaryResponse;
import com.tcs.lms.usermanagement.dto.UpdatePasswordHashRequest;
import com.tcs.lms.usermanagement.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Internal routes under {@code /api/users} consumed by other services, not the
 * Angular frontend. These are intentionally NOT routed through the Gateway's
 * admin path; they are reached service-to-service over {@code lb://}.
 *
 * <ul>
 *   <li>{@code GET /api/users/by-email/{email}} &mdash; Auth credential lookup
 *       (spec USR-03 / AUTH-01). Returns hash + status.</li>
 *   <li>{@code GET /api/users/{userId}/credentials} &mdash; Auth lookup by id
 *       (refresh / reset). Returns hash + status.</li>
 *   <li>{@code GET /api/users/active-summary} &mdash; Analytics enrichment
 *       (spec USR-11).</li>
 *   <li>{@code PUT /api/users/{userId}/password-hash} &mdash; Auth persists a
 *       new bcrypt hash (spec Section 4.2; User Management owns the hash).</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Management (Internal)", description = "Service-to-service routes for Auth and Analytics")
public class InternalUserController {

    private final UserService userService;

    @GetMapping("/by-email/{email}")
    @Operation(summary = "Credential lookup by email (Auth)",
            description = "Internal: returns user including passwordHash and status for credential verification.")
    public ResponseEntity<CredentialResponse> getByEmail(@PathVariable String email) {
        return ResponseEntity.ok(userService.getCredentialByEmail(email));
    }

    @GetMapping("/{userId}/credentials")
    @Operation(summary = "Credential lookup by id (Auth)",
            description = "Internal: returns user including passwordHash and status, used on refresh/reset.")
    public ResponseEntity<CredentialResponse> getCredentialById(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getCredentialById(userId));
    }

    @GetMapping("/active-summary")
    @Operation(summary = "Active staff summary (Analytics)",
            description = "Internal: returns [{staffId, name, roles, status}] for ACTIVE staff.")
    public ResponseEntity<List<StaffSummaryResponse>> getActiveSummary() {
        return ResponseEntity.ok(userService.getActiveSummary());
    }

    @PutMapping("/{userId}/password-hash")
    @Operation(summary = "Update password hash (Auth)",
            description = "Internal: persists a new bcrypt hash computed by the Auth Service.")
    public ResponseEntity<MessageResponse> updatePasswordHash(
            @PathVariable Long userId,
            @Valid @RequestBody UpdatePasswordHashRequest request) {
        userService.updatePasswordHash(userId, request.getPasswordHash());
        return ResponseEntity.ok(new MessageResponse("Password hash updated"));
    }
}
