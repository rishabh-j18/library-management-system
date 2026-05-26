package com.tcs.lms.issuance.exception;

/** Thrown when an issue record or copy does not exist. HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
