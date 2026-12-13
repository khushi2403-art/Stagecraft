package com.stagecraft.model;

import com.stagecraft.interfaces.Bookable;
import java.io.Serializable;

/**
 * Represents a physical shooting location or studio set.
 * Implements Bookable to participate in scheduling and conflict resolution.
 */
public class Location implements Bookable, Serializable {
    private static final long serialVersionUID = 1L;

    private String locationId;
    private String name;
    private String address;
    private double dailyRate;
    private boolean booked;

    public Location(String locationId, String name, String address, double dailyRate) {
        this.locationId = locationId;
        this.name = name;
        this.address = address;
        this.dailyRate = Math.max(0, dailyRate);
        this.booked = false;
    }

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public double getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(double dailyRate) {
        this.dailyRate = Math.max(0, dailyRate);
    }

    @Override
    public boolean isBooked() {
        return booked;
    }

    @Override
    public void book() {
        this.booked = true;
    }

    @Override
    public void release() {
        this.booked = false;
    }

    @Override
    public String getIdentifier() {
        return this.locationId;
    }

    @Override
    public String toString() {
        return String.format("ID: %-8s | Name: %-28s | Rate: Rs. %,10.2f/day | Booked: %-5s | Address: %s",
                locationId, name, dailyRate, (booked ? "YES" : "NO"), address);
    }
}

