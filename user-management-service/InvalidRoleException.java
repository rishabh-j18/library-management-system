package com.tcs.lms.usermanagement.exception;

/**
 * Thrown when a supplied role is not one of ADMIN/LIBRARIAN/MANAGER.
 * Maps to HTTP 400 (spec USR-01 / USR-09).
 */
public class InvalidRoleException extends RuntimeException {
    public InvalidRoleException(String message) {
        super(message);
    }
}
