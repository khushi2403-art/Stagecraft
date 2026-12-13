package com.stagecraft.exception;

/**
 * Thrown when an overlapping schedule occurs for locations, scenes, or assigned personnel.
 */
public class SchedulingConflictException extends Exception {
    private static final long serialVersionUID = 1L;

    public SchedulingConflictException(String message) {
        super(message);
    }
}

