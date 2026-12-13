package com.stagecraft.ui;

import com.stagecraft.exception.EquipmentUnavailableException;
import com.stagecraft.model.Equipment;
import com.stagecraft.model.MaintenanceRecord;
import com.stagecraft.service.EquipmentService;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Console submenu for managing equipment inventory, checkouts, returns,
 * and maintenance/repair lifecycle tracking.
 */
public class EquipmentMenu {
    private final EquipmentService equipmentService;

    public EquipmentMenu(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    public void display() {
        boolean back = false;
        while (!back) {
            ConsoleUI.printMenuHeader("EQUIPMENT & MAINTENANCE", "Inventory, Allocation & Repair History");
            ConsoleUI.printMenuOption(1, "Register New Equipment");
            ConsoleUI.printMenuOption(2, "Update Equipment Details");
            ConsoleUI.printMenuOption(3, "View All Equipment Inventory");
            ConsoleUI.printMenuOption(4, "View Available Operational Equipment");
            ConsoleUI.printMenuOption(5, "Filter Equipment by Category");
            ConsoleUI.printMenuOption(6, "Allocate Equipment (Blocks Damaged/Maintenance)");
            ConsoleUI.printMenuOption(7, "Release Equipment (Return to Inventory)");
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(8, "Mark Equipment Under Maintenance & Log Repair", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuOption(9, "Mark Equipment as Damaged", ConsoleUI.BRIGHT_RED);
            ConsoleUI.printMenuOption(10, "Complete Maintenance (Return to Operational)", ConsoleUI.BRIGHT_GREEN);
            ConsoleUI.printMenuOption(11, "View Equipment Maintenance History", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuOption(12, "Display Equipment Due for Maintenance", ConsoleUI.BRIGHT_MAGENTA);
            ConsoleUI.printMenuOption(13, "Delete Equipment Record");
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(14, "Return to Previous Menu", ConsoleUI.BRIGHT_YELLOW);
            ConsoleUI.printMenuFooter();

            int choice = InputUtil.readInt("Select an option (1-14): ", 1, 14);
            switch (choice) {
                case 1:
                    registerEquipment();
                    InputUtil.pressEnterToContinue();
                    break;
                case 2:
                    updateEquipment();
                    InputUtil.pressEnterToContinue();
                    break;
                case 3:
                    viewAllEquipment();
                    InputUtil.pressEnterToContinue();
                    break;
                case 4:
                    viewAvailableEquipment();
                    InputUtil.pressEnterToContinue();
                    break;
                case 5:
                    filterByCategory();
                    InputUtil.pressEnterToContinue();
                    break;
                case 6:
                    allocateEquipment();
                    InputUtil.pressEnterToContinue();
                    break;
                case 7:
                    releaseEquipment();
                    InputUtil.pressEnterToContinue();
                    break;
                case 8:
                    markUnderMaintenance();
                    InputUtil.pressEnterToContinue();
                    break;
                case 9:
                    markDamaged();
                    InputUtil.pressEnterToContinue();
                    break;
                case 10:
                    completeMaintenance();
                    InputUtil.pressEnterToContinue();
                    break;
                case 11:
                    viewMaintenanceHistory();
                    InputUtil.pressEnterToContinue();
                    break;
                case 12:
                    viewEquipmentDueForMaintenance();
                    InputUtil.pressEnterToContinue();
                    break;
                case 13:
                    deleteEquipment();
                    InputUtil.pressEnterToContinue();
                    break;
                case 14:
                    back = true;
                    break;
            }
        }
    }

    private void registerEquipment() {
        ConsoleUI.printSectionTitle("Register Equipment");
        String id = InputUtil.readString("Enter Equipment ID (e.g., EQ-06): ");
        String name = InputUtil.readString("Enter Equipment Name: ");
        String cat = InputUtil.readString("Enter Category (Camera / Lighting / Audio / Grip): ");
        double rate = InputUtil.readDouble("Enter Daily Rental Rate (Rs/INR): ", 0.0);

        try {
            equipmentService.registerEquipment(id, name, cat, rate);
            ConsoleUI.printSuccess("Equipment registered successfully!");
        } catch (IllegalArgumentException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void updateEquipment() {
        ConsoleUI.printSectionTitle("Update Equipment Details");
        String id = InputUtil.readString("Enter Equipment ID (e.g., EQ-01): ");
        Equipment eq = equipmentService.getEquipmentById(id);
        if (eq == null) {
            ConsoleUI.printError("Equipment ID '" + id + "' not found.");
            return;
        }
        String name = InputUtil.readOptionalString("New Equipment Name", eq.getName());
        String cat = InputUtil.readOptionalString("New Category", eq.getCategory());
        double rate = InputUtil.readDouble("New Daily Rental Rate (Rs/INR): ", 0.0);

        if (equipmentService.updateEquipment(id, name, cat, rate)) {
            ConsoleUI.printSuccess("Equipment [" + id + "] updated successfully!");
        }
    }

    private void viewAllEquipment() {
        ConsoleUI.printSectionTitle("All Equipment Inventory");
        List<Equipment> list = equipmentService.getAllEquipment();
        if (list.isEmpty()) {
            ConsoleUI.printWarning("No equipment in inventory.");
            return;
        }
        printEquipmentTable(list);
    }

    private void viewAvailableEquipment() {
        ConsoleUI.printSectionTitle("Available Operational Equipment");
        List<Equipment> list = equipmentService.getAvailableEquipment();
        if (list.isEmpty()) {
            ConsoleUI.printWarning("No operational equipment is currently available.");
            return;
        }
        printEquipmentTable(list);
    }

    private void filterByCategory() {
        ConsoleUI.printSectionTitle("Filter by Category");
        String cat = InputUtil.readString("Enter Category (Camera / Lighting / Audio / Grip): ");
        List<Equipment> list = equipmentService.getEquipmentByCategory(cat);
        if (list.isEmpty()) {
            ConsoleUI.printWarning("No equipment found in category '" + cat + "'.");
            return;
        }
        printEquipmentTable(list);
    }

    private void allocateEquipment() {
        ConsoleUI.printSectionTitle("Allocate Equipment");
        String id = InputUtil.readString("Enter Equipment ID to allocate: ");
        try {
            equipmentService.allocateEquipment(id);
            ConsoleUI.printSuccess("Equipment '" + id + "' successfully allocated.");
        } catch (EquipmentUnavailableException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void releaseEquipment() {
        ConsoleUI.printSectionTitle("Release Equipment");
        String id = InputUtil.readString("Enter Equipment ID to release: ");
        equipmentService.releaseEquipment(id);
        ConsoleUI.printSuccess("Equipment '" + id + "' released from booking.");
    }

    private void markUnderMaintenance() {
        ConsoleUI.printSectionTitle("Mark Equipment Under Maintenance");
        String recordId = InputUtil.readString("Enter Maintenance Record ID (e.g., MNT-03): ");
        String eqId = InputUtil.readString("Enter Equipment ID (e.g., EQ-01): ");
        LocalDate maintDate = InputUtil.readLocalDate("Enter Maintenance Date");
        double repairCost = InputUtil.readDouble("Enter Repair Cost (Rs/INR): ", 0.0);
        String description = InputUtil.readString("Enter Maintenance / Repair Description: ");
        LocalDate nextDue = InputUtil.readLocalDate("Enter Next Maintenance Due Date");

        try {
            equipmentService.markUnderMaintenance(recordId, eqId, maintDate, repairCost, description, nextDue);
            ConsoleUI.printSuccess("Equipment [" + eqId + "] marked UNDER_MAINTENANCE and repair log saved.");
        } catch (EquipmentUnavailableException | IllegalArgumentException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void markDamaged() {
        ConsoleUI.printSectionTitle("Mark Equipment as Damaged");
        String eqId = InputUtil.readString("Enter Equipment ID: ");
        try {
            equipmentService.markDamaged(eqId);
            ConsoleUI.printWarning("Equipment [" + eqId + "] marked as DAMAGED. Allocation is now blocked.");
        } catch (EquipmentUnavailableException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void completeMaintenance() {
        ConsoleUI.printSectionTitle("Complete Maintenance");
        String eqId = InputUtil.readString("Enter Equipment ID to restore to OPERATIONAL: ");
        LocalDate nextDue = InputUtil.readLocalDate("Enter Next Scheduled Maintenance Date");
        try {
            equipmentService.completeMaintenance(eqId, nextDue);
            ConsoleUI.printSuccess("Equipment [" + eqId + "] is now OPERATIONAL and available for allocation.");
        } catch (EquipmentUnavailableException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void viewMaintenanceHistory() {
        ConsoleUI.printSectionTitle("Equipment Maintenance History");
        String eqId = InputUtil.readOptionalString("Filter by Equipment ID (leave blank for all)", "");
        List<MaintenanceRecord> records = equipmentService.getMaintenanceHistory(eqId);
        if (records.isEmpty()) {
            ConsoleUI.printWarning("No maintenance records found.");
            return;
        }
        String[] headers = {"Rec ID", "Gear ID", "Date", "Repair Cost", "Description"};
        List<String[]> rows = new ArrayList<>();
        for (MaintenanceRecord mr : records) {
            rows.add(new String[]{
                    mr.getRecordId(),
                    mr.getEquipmentId(),
                    mr.getMaintenanceDate().toString(),
                    ConsoleUI.formatMoney(mr.getRepairCost()),
                    ConsoleUI.truncate(mr.getDescription(), 42)
            });
        }
        ConsoleUI.printTable(headers, rows);
        ConsoleUI.printInfo("Total Repair Cost: " + ConsoleUI.formatMoney(equipmentService.getTotalRepairCost(eqId)));
    }

    private void viewEquipmentDueForMaintenance() {
        ConsoleUI.printSectionTitle("Equipment Due for Maintenance");
        int days = InputUtil.readInt("Show equipment due within how many days? (e.g., 15): ", 0, 365);
        List<Equipment> due = equipmentService.getEquipmentDueForMaintenance(days);
        if (due.isEmpty()) {
            ConsoleUI.printSuccess("No equipment is due for maintenance within the next " + days + " days.");
            return;
        }
        printEquipmentTable(due);
    }

    private void deleteEquipment() {
        ConsoleUI.printSectionTitle("Delete Equipment");
        String id = InputUtil.readString("Enter Equipment ID to delete: ");
        if (InputUtil.readConfirmation("Delete equipment record permanently?")) {
            if (equipmentService.deleteEquipment(id)) {
                ConsoleUI.printSuccess("Equipment removed from inventory.");
            } else {
                ConsoleUI.printError("Equipment ID not found.");
            }
        }
    }

    private void printEquipmentTable(List<Equipment> list) {
        String[] headers = {"ID", "Equipment Name", "Category", "Daily Rate", "Booking", "Condition", "Maint. Due"};
        List<String[]> rows = new ArrayList<>();
        for (Equipment eq : list) {
            rows.add(new String[]{
                    eq.getEquipmentId(),
                    ConsoleUI.truncate(eq.getName(), 28),
                    eq.getCategory(),
                    ConsoleUI.formatMoney(eq.getDailyRate()) + "/day",
                    eq.isBooked() ? "BOOKED" : "AVAILABLE",
                    eq.getCondition().name(),
                    eq.getNextMaintenanceDueDate() != null ? eq.getNextMaintenanceDueDate().toString() : "N/A"
            });
        }
        ConsoleUI.printTable(headers, rows);
    }
}
