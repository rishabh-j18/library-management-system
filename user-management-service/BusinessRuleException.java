package com.tcs.lms.usermanagement.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown for business-rule violations that map to a specific HTTP status, e.g.:
 *  - removing the last role from a user -> 400 (spec USR-10)
 *  - deleting a user with active issue records -> 409 (spec USR-05)
 * Carries the intended status so the handler can map it precisely.
 */
public class BusinessRuleException extends RuntimeException {
    private final HttpStatus status;

    public BusinessRuleException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
