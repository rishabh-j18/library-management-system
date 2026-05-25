package com.tcs.lms.auth.exception;

/**
 * Thrown when login credentials are wrong, the user is soft-deleted, or a
 * token is invalid. Maps to HTTP 401. The message is deliberately generic
 * ("Invalid credentials") so as not to reveal which field was wrong
 * (spec AUTH-01 validation rules).
 */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
