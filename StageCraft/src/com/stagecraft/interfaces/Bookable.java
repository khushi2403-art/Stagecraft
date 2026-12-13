package com.stagecraft.interfaces;

/**
 * Interface representing resources that can be reserved or booked for production activities,
 * such as locations and equipment.
 */
public interface Bookable {
    boolean isBooked();
    void book();
    void release();
    String getIdentifier();
}

