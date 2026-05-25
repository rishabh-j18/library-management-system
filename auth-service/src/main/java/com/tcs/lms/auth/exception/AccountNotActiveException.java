package com.tcs.lms.auth.exception;

/**
 * Thrown when an INACTIVE or SUSPENDED user attempts to log in.
 * Maps to HTTP 403 (spec AUTH-01: "Account is not active").
 */
public class AccountNotActiveException extends RuntimeException {
    public AccountNotActiveException(String message) {
        super(message);
    }
}
