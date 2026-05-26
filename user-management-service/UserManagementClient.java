package com.tcs.lms.auth.client;

import com.tcs.lms.auth.dto.UpdatePasswordHashRequest;
import com.tcs.lms.auth.dto.UserCredentialResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Declarative HTTP client for the User Management Service.
 *
 * <p>Auth Service does not own staff data; it calls User Management over
 * {@code lb://user-management-service} (Eureka-resolved) to verify credentials
 * during login (spec AUTH-01) and to look up a staff member for an admin
 * password reset (spec AUTH-06).</p>
 *
 * <p>The {@code /api/users/by-email/{email}} and
 * {@code /api/users/{id}/credentials} routes are the internal User Management
 * contracts this client depends on; both return the password hash and status
 * (see {@link UserCredentialResponse}).</p>
 */
@FeignClient(name = "user-management-service")
public interface UserManagementClient {

    /**
     * Verify-credentials lookup used during login. Returns the user including
     * passwordHash and status, or 404 if no such (non-deleted) user exists.
     */
    @GetMapping("/api/users/by-email/{email}")
    UserCredentialResponse getByEmail(@PathVariable("email") String email);

    /**
     * Fetch a user by id including hash + status, used on refresh (re-resolve
     * role) and when an Admin triggers a password reset (spec AUTH-02 / AUTH-06).
     * Uses the internal credentials route, not the public admin route, because
     * the hash and status are required.
     */
    @GetMapping("/api/users/{userId}/credentials")
    UserCredentialResponse getById(@PathVariable("userId") String userId);

    /**
     * Persist a new bcrypt password hash for a staff member. User Management
     * owns the password hash (spec Section 4.2), so the actual write happens
     * there; Auth computes the hash and delegates storage. This is an internal
     * route (not exposed via the Gateway).
     */
    @PutMapping("/api/users/{userId}/password-hash")
    void updatePasswordHash(@PathVariable("userId") String userId,
                            @RequestBody UpdatePasswordHashRequest request);
}
