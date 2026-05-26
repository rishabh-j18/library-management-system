package com.tcs.lms.analytics.exception;

/** Thrown when requested analytics data is not yet computed/available. HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
