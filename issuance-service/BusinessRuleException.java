package com.tcs.lms.issuance.exception;

import org.springframework.http.HttpStatus;

/**
 * Business-rule violation with a specific HTTP status, e.g.:
 *  - copy not AVAILABLE on issue -> 400 (spec ISS-01)
 *  - credits exceed available / fine -> 400 (spec ISS-03)
 *  - paying a zero/already-paid fine -> 400 (spec ISS-04)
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
