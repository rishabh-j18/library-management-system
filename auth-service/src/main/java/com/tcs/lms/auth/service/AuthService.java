package com.tcs.lms.auth.service;

import com.tcs.lms.auth.client.UserManagementClient;
import com.tcs.lms.auth.dto.ChangePasswordRequest;
import com.tcs.lms.auth.dto.LoginRequest;
import com.tcs.lms.auth.dto.LoginResponse;
import com.tcs.lms.auth.dto.RefreshResponse;
import com.tcs.lms.auth.dto.ResetPasswordConfirmRequest;
import com.tcs.lms.auth.dto.ResetPasswordResponse;
import com.tcs.lms.auth.dto.UpdatePasswordHashRequest;
import com.tcs.lms.auth.dto.UserCredentialResponse;
import com.tcs.lms.auth.dto.ValidateResponse;
import com.tcs.lms.auth.entity.PasswordResetToken;
import com.tcs.lms.auth.entity.RefreshToken;
import com.tcs.lms.auth.exception.AccountNotActiveException;
import com.tcs.lms.auth.exception.InvalidCredentialsException;
import com.tcs.lms.auth.exception.InvalidTokenException;
import com.tcs.lms.auth.exception.ResourceNotFoundException;
import com.tcs.lms.auth.exception.TokenExpiredException;
import com.tcs.lms.auth.repository.PasswordResetTokenRepository;
import com.tcs.lms.auth.repository.RefreshTokenRepository;
import com.tcs.lms.auth.util.JwtUtil;
import feign.FeignException;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.Set;
import java.util.UUID;

/**
 * Core authentication business logic (spec Section 4.1).
 *
 * <p>This service never stores staff data; it delegates credential lookup to
 * the User Management Service via {@link UserManagementClient}. It owns only the
 * token tables (refresh + password-reset).</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserManagementClient userManagementClient;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Value("${jwt.refresh-token-validity-days:7}")
    private long refreshTokenValidityDays;

    @Value("${auth.reset-token-validity-hours:24}")
    private long resetTokenValidityHours;

    private static final String STATUS_ACTIVE = "ACTIVE";

    // =====================================================================
    // AUTH-01 - Login
    // =====================================================================

    /**
     * Authenticate with email + password, returning an access + refresh token.
     * Validation rules per spec AUTH-01:
     *  - invalid credentials / soft-deleted / not found -> 401 (generic message)
     *  - INACTIVE or SUSPENDED -> 403 "Account is not active"
     */
    @Transactional
    public LoginResponse login(LoginRequest request) {
        UserCredentialResponse user = lookupByEmailOrInvalid(request.getEmail());

        // Soft-deleted users are treated as not found (spec AUTH-01).
        if (user.getDeletedAt() != null) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        // Verify password against the stored bcrypt hash.
        if (user.getPasswordHash() == null
                || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        // Only ACTIVE users may log in.
        if (!STATUS_ACTIVE.equalsIgnoreCase(user.getStatus())) {
            throw new AccountNotActiveException("Account is not active");
        }

        String effectiveRole = resolveEffectiveRole(user.getRoles());
        String accessToken = jwtUtil.generateAccessToken(user.getId(), effectiveRole);
        RefreshToken refreshToken = createRefreshToken(user.getId());

        log.info("Login success for staffId={} role={}", user.getId(), effectiveRole);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .role(effectiveRole)
                .roles(user.getRoles() == null ? Collections.emptySet() : user.getRoles())
                .staffId(user.getId())
                .expiresAt(jwtUtil.getAccessTokenExpiry())
                .build();
    }

    // =====================================================================
    // AUTH-02 - Token Refresh
    // =====================================================================

    /**
     * Exchange a valid refresh token for a new access token. The refresh token
     * itself is NOT rotated (spec AUTH-02): it is reused until its own expiry.
     */
    @Transactional(readOnly = true)
    public RefreshResponse refresh(String refreshTokenValue) {
        RefreshToken stored = refreshTokenRepository.findByToken(refreshTokenValue)
                .orElseThrow(() -> new InvalidTokenException("Refresh token invalid"));

        if (stored.isRevoked()) {
            throw new InvalidTokenException("Refresh token invalid");
        }
        if (Instant.now().isAfter(stored.getExpiresAt())) {
            throw new TokenExpiredException("Refresh token expired — please login again");
        }

        // Re-resolve the current role so a role change is reflected on refresh.
        String role;
        try {
            UserCredentialResponse user = userManagementClient.getById(stored.getStaffId());
            role = resolveEffectiveRole(user.getRoles());
        } catch (FeignException.NotFound e) {
            throw new InvalidTokenException("Refresh token invalid");
        }

        String accessToken = jwtUtil.generateAccessToken(stored.getStaffId(), role);
        return RefreshResponse.builder()
                .accessToken(accessToken)
                .expiresAt(jwtUtil.getAccessTokenExpiry())
                .build();
    }

    // =====================================================================
    // AUTH-03 - Token Validation (called by Gateway on every request)
    // =====================================================================

    /**
     * Validate an access token's signature + expiry and return {staffId, role}.
     * Throws TokenExpired / InvalidToken which map to 401 (spec AUTH-03).
     */
    public ValidateResponse validate(String bearerToken) {
        String token = stripBearer(bearerToken);
        Claims claims = jwtUtil.parseAndValidate(token);
        return ValidateResponse.builder()
                .staffId(claims.getSubject())
                .role(claims.get("role", String.class))
                .build();
    }

    // =====================================================================
    // AUTH-04 - Logout
    // =====================================================================

    /**
     * Revoke all refresh tokens for the staff member identified by the access
     * token. The access token remains technically valid until its 15-min
     * natural expiry (acceptable for training scope, spec AUTH-04).
     */
    @Transactional
    public void logout(String bearerToken) {
        String token = stripBearer(bearerToken);
        String staffId = jwtUtil.parseAndValidate(token).getSubject();
        int revoked = refreshTokenRepository.revokeAllForStaff(staffId);
        log.info("Logout: revoked {} refresh token(s) for staffId={}", revoked, staffId);
    }

    // =====================================================================
    // AUTH-05 - Change Password (own account)
    // =====================================================================

    /**
     * Change the caller's own password. Verifies the current password against
     * User Management's stored hash, then writes the new hash back via User
     * Management and revokes all refresh tokens (forced re-login everywhere).
     *
     * <p>Note: persisting the new hash requires a write endpoint on User
     * Management (it owns the password hash, spec Section 4.2). This method
     * encodes the new password and calls that service; the exact write contract
     * is owned by User Management.</p>
     */
    @Transactional
    public void changePassword(String staffId, ChangePasswordRequest request) {
        UserCredentialResponse user;
        try {
            user = userManagementClient.getById(staffId);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("User not found");
        }

        if (user.getPasswordHash() == null
                || !passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Current password is incorrect");
        }

        String newHash = passwordEncoder.encode(request.getNewPassword());
        // Delegate the actual hash update to User Management (it owns the hash).
        // See UserManagementClient — a password-update route is expected there.
        applyNewPasswordHash(staffId, newHash);

        // Force re-login on all devices (spec AUTH-05).
        refreshTokenRepository.revokeAllForStaff(staffId);
        log.info("Password changed for staffId={}; all refresh tokens revoked", staffId);
    }

    // =====================================================================
    // AUTH-06 - Admin Password Reset
    // =====================================================================

    /**
     * Admin triggers a reset for a staff member. Since there is no email system,
     * the single-use reset token (24h expiry) is returned for the Admin to
     * relay manually (spec AUTH-06).
     */
    @Transactional
    public ResetPasswordResponse adminResetPassword(String staffId) {
        try {
            userManagementClient.getById(staffId); // ensure the staff exists
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("User not found");
        }

        PasswordResetToken token = PasswordResetToken.builder()
                .staffId(staffId)
                .resetToken(UUID.randomUUID().toString())
                .expiresAt(Instant.now().plus(resetTokenValidityHours, ChronoUnit.HOURS))
                .used(false)
                .build();
        passwordResetTokenRepository.save(token);

        log.info("Admin reset token issued for staffId={}", staffId);
        return ResetPasswordResponse.builder()
                .resetToken(token.getResetToken())
                .expiresAt(token.getExpiresAt())
                .build();
    }

    /**
     * Confirm a reset with the token + new password. Single-use: the token is
     * invalidated after use (spec AUTH-06).
     */
    @Transactional
    public void confirmResetPassword(ResetPasswordConfirmRequest request) {
        PasswordResetToken token = passwordResetTokenRepository.findByResetToken(request.getResetToken())
                .orElseThrow(() -> new InvalidTokenException("Invalid reset token"));

        if (!token.isUsable()) {
            throw new InvalidTokenException("Reset token expired or already used");
        }

        String newHash = passwordEncoder.encode(request.getNewPassword());
        applyNewPasswordHash(token.getStaffId(), newHash);

        token.setUsed(true);
        passwordResetTokenRepository.save(token);

        // Revoke existing sessions for safety.
        refreshTokenRepository.revokeAllForStaff(token.getStaffId());
        log.info("Password reset confirmed for staffId={}", token.getStaffId());
    }

    // =====================================================================
    // Helpers
    // =====================================================================

    private UserCredentialResponse lookupByEmailOrInvalid(String email) {
        try {
            return userManagementClient.getByEmail(email);
        } catch (FeignException.NotFound e) {
            // Do not reveal that the email is unknown (spec AUTH-01).
            throw new InvalidCredentialsException("Invalid credentials");
        }
    }

    private RefreshToken createRefreshToken(String staffId) {
        RefreshToken refreshToken = RefreshToken.builder()
                .staffId(staffId)
                .token(UUID.randomUUID().toString())
                .expiresAt(Instant.now().plus(refreshTokenValidityDays, ChronoUnit.DAYS))
                .revoked(false)
                .build();
        return refreshTokenRepository.save(refreshToken);
    }

    /**
     * Resolve a single effective role from the user's role set.
     * Honours the hierarchy ADMIN > LIBRARIAN > MANAGER (spec Section 2.1).
     */
    private String resolveEffectiveRole(Set<String> roles) {
        if (roles == null || roles.isEmpty()) {
            return "MANAGER"; // safest least-privilege default
        }
        if (roles.contains("ADMIN")) return "ADMIN";
        if (roles.contains("LIBRARIAN")) return "LIBRARIAN";
        return "MANAGER";
    }

    private String stripBearer(String headerValue) {
        if (headerValue == null) {
            throw new InvalidTokenException("Missing Authorization header");
        }
        String trimmed = headerValue.trim();
        if (trimmed.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return trimmed.substring(7).trim();
        }
        return trimmed;
    }

    /**
     * Push a new bcrypt hash to User Management. User Management owns the
     * password hash (spec Section 4.2), so the write happens there.
     */
    private void applyNewPasswordHash(String staffId, String newHash) {
        try {
            userManagementClient.updatePasswordHash(staffId,
                    UpdatePasswordHashRequest.builder().passwordHash(newHash).build());
            log.debug("Persisted new password hash for staffId={} via User Management", staffId);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("User not found");
        }
    }
}
