package com.tcs.lms.auth.exception;

/** Thrown when a referenced resource (e.g. staff member) does not exist. Maps to HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
