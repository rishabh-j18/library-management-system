package com.tcs.lms.catalogue.exception;

/** Thrown on a uniqueness violation (e.g. ISBN already registered). HTTP 409. */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
