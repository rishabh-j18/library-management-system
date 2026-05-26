package com.tcs.lms.catalogue.exception;

import org.springframework.http.HttpStatus;

/**
 * Business-rule violation with a specific HTTP status, e.g.:
 *  - delete a book with active issued copies -> 409 (spec CAT-01)
 *  - delete a category that still has books -> 409 (spec CAT-05)
 *  - invalid copy status transition -> 400 (spec CAT-04)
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
