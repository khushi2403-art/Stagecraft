package com.stagecraft.exception;

/**
 * Thrown when an equipment item cannot be allocated because it is already booked,
 * under maintenance, or not found in inventory.
 */
public class EquipmentUnavailableException extends Exception {
    private static final long serialVersionUID = 1L;

    public EquipmentUnavailableException(String message) {
        super(message);
    }
}

