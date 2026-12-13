package com.stagecraft.exception;

/**
 * Thrown when an operation targets a production ID that does not exist in the system.
 */
public class ProductionNotFoundException extends Exception {
    private static final long serialVersionUID = 1L;

    public ProductionNotFoundException(String message) {
        super(message);
    }
}

