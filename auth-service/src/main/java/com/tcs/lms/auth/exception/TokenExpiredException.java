package com.tcs.lms.auth.exception;

/**
 * Thrown when an access or refresh token has expired. Maps to HTTP 401
 * (spec AUTH-02 / AUTH-03).
 */
public class TokenExpiredException extends RuntimeException {
    public TokenExpiredException(String message) {
        super(message);
    }
}
