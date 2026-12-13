package com.stagecraft.ui;

import com.stagecraft.model.Location;
import com.stagecraft.service.LocationService;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;
import java.util.ArrayList;
import java.util.List;

/**
 * Console submenu for managing shooting locations and studio sets.
 */
public class LocationMenu {
    private final LocationService locationService;

    public LocationMenu(LocationService locationService) {
        this.locationService = locationService;
    }

    public void display() {
        boolean back = false;
        while (!back) {
            ConsoleUI.printMenuHeader("LOCATION MANAGEMENT", "Studios, Outdoor Sets & Availability");
            ConsoleUI.printMenuOption(1, "Register New Location");
            ConsoleUI.printMenuOption(2, "View All Locations");
            ConsoleUI.printMenuOption(3, "View Currently Available Locations");
            ConsoleUI.printMenuOption(4, "Delete Location");
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(5, "Return to Main Menu", ConsoleUI.BRIGHT_YELLOW);
            ConsoleUI.printMenuFooter();

            int choice = InputUtil.readInt("Select an option (1-5): ", 1, 5);
            switch (choice) {
                case 1:
                    registerLocation();
                    InputUtil.pressEnterToContinue();
                    break;
                case 2:
                    viewAllLocations();
                    InputUtil.pressEnterToContinue();
                    break;
                case 3:
                    viewAvailableLocations();
                    InputUtil.pressEnterToContinue();
                    break;
                case 4:
                    deleteLocation();
                    InputUtil.pressEnterToContinue();
                    break;
                case 5:
                    back = true;
                    break;
            }
        }
    }

    private void registerLocation() {
        ConsoleUI.printSectionTitle("Register Location");
        String id = InputUtil.readString("Enter Location ID (e.g., LOC-04): ");
        String name = InputUtil.readString("Enter Location Name: ");
        String address = InputUtil.readString("Enter Address / Coordinates: ");
        double rate = InputUtil.readDouble("Enter Daily Rental Rate (Rs/INR): ", 0.0);

        try {
            locationService.registerLocation(id, name, address, rate);
            ConsoleUI.printSuccess("Location registered successfully!");
        } catch (IllegalArgumentException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void viewAllLocations() {
        ConsoleUI.printSectionTitle("All Shooting Locations");
        List<Location> list = locationService.getAllLocations();
        if (list.isEmpty()) {
            ConsoleUI.printWarning("No locations registered.");
            return;
        }
        printLocationTable(list);
    }

    private void viewAvailableLocations() {
        ConsoleUI.printSectionTitle("Available (Unbooked) Locations");
        List<Location> list = locationService.getAvailableLocations();
        if (list.isEmpty()) {
            ConsoleUI.printWarning("No locations currently available.");
            return;
        }
        printLocationTable(list);
    }

    private void deleteLocation() {
        ConsoleUI.printSectionTitle("Delete Location");
        String id = InputUtil.readString("Enter Location ID to delete: ");
        if (InputUtil.readConfirmation("Delete location permanently?")) {
            if (locationService.deleteLocation(id)) {
                ConsoleUI.printSuccess("Location deleted.");
            } else {
                ConsoleUI.printError("Location ID not found.");
            }
        }
    }

    private void printLocationTable(List<Location> list) {
        String[] headers = { "ID", "Location Name", "Address", "Daily Rate", "Status" };
        List<String[]> rows = new ArrayList<>();
        for (Location loc : list) {
            rows.add(new String[] {
                    loc.getLocationId(),
                    ConsoleUI.truncate(loc.getName(), 32),
                    ConsoleUI.truncate(loc.getAddress(), 32),
                    ConsoleUI.formatMoney(loc.getDailyRate()) + "/day",
                    loc.isBooked() ? "BOOKED" : "AVAILABLE"
            });
        }
        ConsoleUI.printTable(headers, rows);
    }
}
