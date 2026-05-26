package com.tcs.lms.analytics.exception;

import org.springframework.http.HttpStatus;

/** Business-rule violation with a specific HTTP status (e.g. insufficient credits -> 400). */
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
