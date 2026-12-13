package com.stagecraft.ui;

import com.stagecraft.concurrency.ProductionSimulator;
import com.stagecraft.model.Equipment;
import com.stagecraft.model.Location;
import com.stagecraft.model.Scene;
import com.stagecraft.service.ScheduleService;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;
import java.util.List;
import java.util.Map;

/**
 * Console submenu for triggering concurrent multithreaded production simulations
 * and demonstrating thread synchronization and race condition prevention.
 */
public class SimulationMenu {
    private final ScheduleService scheduleService;
    private final Map<String, Location> locationInventory;
    private final Map<String, Equipment> equipmentInventory;

    public SimulationMenu(ScheduleService scheduleService,
                          Map<String, Location> locationInventory,
                          Map<String, Equipment> equipmentInventory) {
        this.scheduleService = scheduleService;
        this.locationInventory = locationInventory;
        this.equipmentInventory = equipmentInventory;
    }

    public void display() {
        boolean back = false;
        while (!back) {
            ConsoleUI.printMenuHeader("MULTITHREADED SIMULATION", "Concurrency, Synchronization & Locks");
            ConsoleUI.printMenuOption(1, "Run Concurrent Production Simulation (Movie)", ConsoleUI.BRIGHT_MAGENTA);
            ConsoleUI.printMenuOption(2, "Run Race Condition & Conflict Demo (Same Gear)", ConsoleUI.BRIGHT_MAGENTA);
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(3, "Return to Main Menu", ConsoleUI.BRIGHT_YELLOW);
            ConsoleUI.printMenuFooter();

            int choice = InputUtil.readInt("Select an option (1-3): ", 1, 3);
            switch (choice) {
                case 1:
                    runProductionSimulation();
                    InputUtil.pressEnterToContinue();
                    break;
                case 2:
                    runConflictDemo();
                    InputUtil.pressEnterToContinue();
                    break;
                case 3:
                    back = true;
                    break;
            }
        }
    }

    private void runProductionSimulation() {
        ConsoleUI.printSectionTitle("Concurrent Scene Production");
        String prodId = InputUtil.readString("Enter Production ID to simulate (e.g., PRD-101): ");
        List<Scene> scenes = scheduleService.getScenesByProduction(prodId);

        if (scenes.isEmpty()) {
            ConsoleUI.printWarning("No scenes found for production '" + prodId + "'.");
            return;
        }

        ConsoleUI.printInfo(String.format("Found %d scene(s) for movie '%s'.", scenes.size(), prodId));
        int duration = InputUtil.readInt("Enter simulated shoot duration per scene in ms (e.g., 1500): ", 500, 10000);

        ProductionSimulator simulator = new ProductionSimulator(locationInventory, equipmentInventory);
        simulator.runSimulation(scenes, duration);
    }

    private void runConflictDemo() {
        ConsoleUI.printSectionTitle("Race Condition & Mutual Exclusion Demo");
        ConsoleUI.printInfo("Creates 2 distinct threads attempting to acquire the exact same camera simultaneously.");
        String eqId = InputUtil.readOptionalString("Enter Equipment ID to contest", "EQ-01");

        ProductionSimulator simulator = new ProductionSimulator(locationInventory, equipmentInventory);
        simulator.runConflictDemonstration(eqId);
    }
}
