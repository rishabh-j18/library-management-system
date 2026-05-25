package com.tcs.lms.auth.controller;

import com.tcs.lms.auth.dto.ChangePasswordRequest;
import com.tcs.lms.auth.dto.LoginRequest;
import com.tcs.lms.auth.dto.LoginResponse;
import com.tcs.lms.auth.dto.MessageResponse;
import com.tcs.lms.auth.dto.RefreshRequest;
import com.tcs.lms.auth.dto.RefreshResponse;
import com.tcs.lms.auth.dto.ResetPasswordConfirmRequest;
import com.tcs.lms.auth.dto.ResetPasswordRequest;
import com.tcs.lms.auth.dto.ResetPasswordResponse;
import com.tcs.lms.auth.dto.ValidateResponse;
import com.tcs.lms.auth.service.AuthService;
import com.tcs.lms.auth.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for the Auth Service (spec Section 4.1).
 *
 * <p>Behind the Gateway, the caller's identity for self-service operations
 * (logout, change-password) is taken from the forwarded {@code X-Staff-Id}
 * header when present, falling back to the subject of the supplied bearer
 * token. This keeps the service usable both through the Gateway and directly.</p>
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Login, token lifecycle, and password management")
public class AuthController {

    private static final String STAFF_ID_HEADER = "X-Staff-Id";

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    // ---- AUTH-01 -------------------------------------------------------

    @PostMapping("/login")
    @Operation(summary = "Staff login", description = "Authenticate with email + password; returns access + refresh tokens.")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    // ---- AUTH-02 -------------------------------------------------------

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token", description = "Exchange a valid refresh token for a new access token.")
    public ResponseEntity<RefreshResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok(authService.refresh(request.getRefreshToken()));
    }

    // ---- AUTH-03 -------------------------------------------------------

    @GetMapping("/validate")
    @Operation(summary = "Validate token (Gateway)", description = "Validate a JWT and return {staffId, role}. Called by the Gateway on every request.")
    public ResponseEntity<ValidateResponse> validate(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return ResponseEntity.ok(authService.validate(authorization));
    }

    // ---- AUTH-04 -------------------------------------------------------

    @PostMapping("/logout")
    @Operation(summary = "Logout", description = "Revoke the caller's refresh tokens.")
    public ResponseEntity<MessageResponse> logout(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        authService.logout(authorization);
        return ResponseEntity.ok(new MessageResponse("Logged out successfully"));
    }

    // ---- AUTH-05 -------------------------------------------------------

    @PutMapping("/change-password")
    @Operation(summary = "Change own password", description = "Verify current password, set a new one, and revoke all sessions.")
    public ResponseEntity<MessageResponse> changePassword(
            @RequestHeader(value = STAFF_ID_HEADER, required = false) String staffIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @Valid @RequestBody ChangePasswordRequest request) {
        String staffId = resolveStaffId(staffIdHeader, authorization);
        authService.changePassword(staffId, request);
        return ResponseEntity.ok(new MessageResponse("Password changed successfully"));
    }

    // ---- AUTH-06 -------------------------------------------------------

    @PostMapping("/reset-password")
    @Operation(summary = "Admin password reset", description = "ADMIN triggers a reset; returns a single-use reset token (no email system).")
    public ResponseEntity<ResetPasswordResponse> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {
        return ResponseEntity.ok(authService.adminResetPassword(request.getStaffId()));
    }

    @PostMapping("/reset-password/confirm")
    @Operation(summary = "Confirm password reset", description = "Confirm a reset with the token + new password. Public (no auth header).")
    public ResponseEntity<MessageResponse> confirmResetPassword(
            @Valid @RequestBody ResetPasswordConfirmRequest request) {
        authService.confirmResetPassword(request);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new MessageResponse("Password reset successfully"));
    }

    // -------------------------------------------------------------------

    /**
     * Prefer the Gateway-forwarded X-Staff-Id; if absent (direct call), derive
     * the staffId from the validated bearer token's subject.
     */
    private String resolveStaffId(String staffIdHeader, String authorization) {
        if (staffIdHeader != null && !staffIdHeader.isBlank()) {
            return staffIdHeader;
        }
        String token = authorization != null && authorization.regionMatches(true, 0, "Bearer ", 0, 7)
                ? authorization.substring(7).trim()
                : authorization;
        return jwtUtil.extractStaffId(token);
    }
}
