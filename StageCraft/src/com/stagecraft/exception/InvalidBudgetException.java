package com.stagecraft.exception;

/**
 * Thrown when an invalid budget or expense amount is provided (e.g., negative or zero budget,
 * or expenses exceeding valid boundaries).
 */
public class InvalidBudgetException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidBudgetException(String message) {
        super(message);
    }
}

