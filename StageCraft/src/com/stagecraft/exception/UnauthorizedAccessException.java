package com.stagecraft.exception;

/**
 * Thrown when an authenticated user attempts to access a module, action,
 * or private record not permitted for their assigned Role.
 */
public class UnauthorizedAccessException extends Exception {
    private static final long serialVersionUID = 1L;

    public UnauthorizedAccessException(String message) {
        super(message);
    }
}
