package com.tcs.lms.auth.exception;

/**
 * Thrown when a token is malformed, revoked, or otherwise unusable.
 * Maps to HTTP 401 (spec AUTH-02 / AUTH-03).
 */
public class InvalidTokenException extends RuntimeException {
    public InvalidTokenException(String message) {
        super(message);
    }
}
