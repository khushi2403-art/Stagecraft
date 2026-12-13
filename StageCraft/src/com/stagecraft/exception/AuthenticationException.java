package com.stagecraft.exception;

/**
 * Thrown when user login credentials are invalid, username already exists,
 * or registration details fail validation.
 */
public class AuthenticationException extends Exception {
    private static final long serialVersionUID = 1L;

    public AuthenticationException(String message) {
        super(message);
    }
}
