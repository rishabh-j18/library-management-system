package com.tcs.lms.usermanagement.exception;

/**
 * Thrown when an email is already registered to another (non-deleted) user.
 * Maps to HTTP 409 (spec USR-01: "Email already registered",
 * USR-04: "Email taken by another user").
 */
public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String message) {
        super(message);
    }
}
