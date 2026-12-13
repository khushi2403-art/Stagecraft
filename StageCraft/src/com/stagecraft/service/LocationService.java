package com.stagecraft.service;

import com.stagecraft.model.Location;
import java.util.*;

/**
 * Service managing shooting locations, facilities, and booking statuses.
 */
public class LocationService {
    private final Map<String, Location> locationMap;

    public LocationService(Map<String, Location> locationMap) {
        this.locationMap = locationMap;
    }

    public void registerLocation(String id, String name, String address, double dailyRate) {
        if (locationMap.containsKey(id)) {
            throw new IllegalArgumentException("Location ID '" + id + "' already exists.");
        }
        Location loc = new Location(id, name, address, dailyRate);
        locationMap.put(id, loc);
    }

    public Location getLocationById(String id) {
        return locationMap.get(id);
    }

    public List<Location> getAllLocations() {
        return new ArrayList<>(locationMap.values());
    }

    public List<Location> getAvailableLocations() {
        List<Location> freeLocations = new ArrayList<>();
        for (Location loc : locationMap.values()) {
            if (!loc.isBooked()) {
                freeLocations.add(loc);
            }
        }
        return freeLocations;
    }

    public boolean deleteLocation(String id) {
        return locationMap.remove(id) != null;
    }
}

