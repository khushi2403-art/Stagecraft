package com.stagecraft.ui;

import com.stagecraft.service.*;
import com.stagecraft.storage.DataContainer;
import com.stagecraft.storage.DataManager;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;

/**
 * Primary user interface coordinator. Displays the main console dashboard
 * and routes user selections to all core and CE4 module submenus.
 */
public class MainMenu {
    private final DataContainer container;
    private final ProductionMenu productionMenu;
    private final CastMenu castMenu;
    private final CrewMenu crewMenu;
    private final LocationMenu locationMenu;
    private final EquipmentMenu equipmentMenu;
    private final ScheduleMenu scheduleMenu;
    private final BudgetMenu budgetMenu;
    private final TrackingMenu trackingMenu;
    private final SimulationMenu simulationMenu;
    private final CallSheetMenu callSheetMenu;
    private final CrewTaskMenu crewTaskMenu;
    private final AuditionMenu auditionMenu;
    private final CsvMenu csvMenu;

    public MainMenu(DataContainer container) {
        this.container = container;

        // Initialize Services
        ProductionService productionService = new ProductionService(container.getProductions());
        CastService castService = new CastService(container.getActors());
        CrewService crewService = new CrewService(container.getCrewMembers());
        LocationService locationService = new LocationService(container.getLocations());
        EquipmentService equipmentService = new EquipmentService(
                container.getEquipment(), container.getMaintenanceRecords());
        ScheduleService scheduleService = new ScheduleService(
                container.getScenes(), container.getLocations(), container.getEquipment());
        BudgetService budgetService = new BudgetService(
                container.getExpenses(), container.getProductions());
        ProductionTrackingService trackingService = new ProductionTrackingService(
                container.getScenes(), container.getProductions());
        CallSheetService callSheetService = new CallSheetService(
                container.getProductions(), container.getScenes(), container.getActors(),
                container.getCrewMembers(), container.getLocations(), container.getEquipment());
        CrewTaskService crewTaskService = new CrewTaskService(
                container.getCrewTasks(), container.getCrewMembers());
        AuditionService auditionService = new AuditionService(container.getAuditions());
        CsvService csvService = new CsvService(
                container.getActors(), container.getCrewMembers(),
                container.getExpenses(), container.getEquipment());

        // Initialize Submenus
        this.productionMenu = new ProductionMenu(productionService);
        this.castMenu = new CastMenu(castService);
        this.crewMenu = new CrewMenu(crewService);
        this.locationMenu = new LocationMenu(locationService);
        this.equipmentMenu = new EquipmentMenu(equipmentService);
        this.scheduleMenu = new ScheduleMenu(scheduleService);
        this.budgetMenu = new BudgetMenu(budgetService, productionService);
        this.trackingMenu = new TrackingMenu(trackingService);
        this.simulationMenu = new SimulationMenu(
                scheduleService, container.getLocations(), container.getEquipment());
        this.callSheetMenu = new CallSheetMenu(callSheetService);
        this.crewTaskMenu = new CrewTaskMenu(crewTaskService);
        this.auditionMenu = new AuditionMenu(auditionService, castService);
        this.csvMenu = new CsvMenu(csvService);
    }

    public void start() {
        boolean running = true;
        while (running) {
            printBanner();
            int choice = InputUtil.readInt("Select an option (1-15): ", 1, 15);
            switch (choice) {
                case 1:
                    productionMenu.display();
                    break;
                case 2:
                    castMenu.display();
                    break;
                case 3:
                    crewMenu.display();
                    break;
                case 4:
                    locationMenu.display();
                    break;
                case 5:
                    equipmentMenu.display();
                    break;
                case 6:
                    scheduleMenu.display();
                    break;
                case 7:
                    budgetMenu.display();
                    break;
                case 8:
                    trackingMenu.display();
                    break;
                case 9:
                    simulationMenu.display();
                    break;
                case 10:
                    callSheetMenu.display();
                    break;
                case 11:
                    crewTaskMenu.display();
                    break;
                case 12:
                    auditionMenu.display();
                    break;
                case 13:
                    csvMenu.display();
                    break;
                case 14:
                    if (DataManager.saveData(container)) {
                        ConsoleUI.printSuccess("All changes saved to storage.");
                    } else {
                        ConsoleUI.printError("Failed to save data.");
                    }
                    InputUtil.pressEnterToContinue();
                    break;
                case 15:
                    if (InputUtil.readConfirmation("Save all changes before exiting?")) {
                        DataManager.saveData(container);
                    }
                    System.out.println("\n" + ConsoleUI.BRIGHT_GREEN
                            + "Thank you for using StageCraft Film & Production Manager. Goodbye!"
                            + ConsoleUI.RESET);
                    running = false;
                    break;
            }
        }
    }

    private void printBanner() {
        ConsoleUI.printMenuHeader("STAGECRAFT DASHBOARD", "Film & Production Manager (CE4 Edition)");
        ConsoleUI.printMenuOption(1, "Production Management");
        ConsoleUI.printMenuOption(2, "Cast Management");
        ConsoleUI.printMenuOption(3, "Crew Management");
        ConsoleUI.printMenuOption(4, "Location Management");
        ConsoleUI.printMenuOption(5, "Equipment & Maintenance Management");
        ConsoleUI.printMenuOption(6, "Shooting Schedule & Priority Manager");
        ConsoleUI.printMenuOption(7, "Budget & Financial Analytics");
        ConsoleUI.printMenuOption(8, "Production Tracking");
        ConsoleUI.printMenuOption(9, "Multithreaded Production Simulation", ConsoleUI.BRIGHT_MAGENTA);
        ConsoleUI.printMenuDivider();
        ConsoleUI.printMenuOption(10, "Call Sheet Generator", ConsoleUI.BRIGHT_CYAN);
        ConsoleUI.printMenuOption(11, "Crew Task & Assignment Management", ConsoleUI.BRIGHT_CYAN);
        ConsoleUI.printMenuOption(12, "Actor Audition & Casting Management", ConsoleUI.BRIGHT_CYAN);
        ConsoleUI.printMenuOption(13, "CSV Import & Export", ConsoleUI.BRIGHT_CYAN);
        ConsoleUI.printMenuDivider();
        ConsoleUI.printMenuOption(14, "Save Data", ConsoleUI.BRIGHT_GREEN);
        ConsoleUI.printMenuOption(15, "Exit", ConsoleUI.BRIGHT_RED);
        ConsoleUI.printMenuFooter();
    }
}
