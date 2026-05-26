package com.tcs.lms.usermanagement.entity;

/**
 * Staff account status (spec Section 2.2).
 *
 * <ul>
 *   <li>{@code ACTIVE}    - can login and operate.</li>
 *   <li>{@code INACTIVE}  - account exists, login blocked, data preserved.</li>
 *   <li>{@code SUSPENDED} - temporarily locked; stricter than INACTIVE; requires
 *       Admin reinstatement. Auth blocks login with a distinct message.</li>
 * </ul>
 */
public enum UserStatus {
    ACTIVE,
    INACTIVE,
    SUSPENDED
}
