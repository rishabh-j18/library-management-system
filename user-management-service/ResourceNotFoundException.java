package com.tcs.lms.usermanagement.exception;

/** Thrown when a user does not exist (or is soft-deleted). Maps to HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
