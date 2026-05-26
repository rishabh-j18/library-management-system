package com.tcs.lms.catalogue.exception;

/** Thrown when a catalogue resource does not exist (or is soft-deleted). HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
