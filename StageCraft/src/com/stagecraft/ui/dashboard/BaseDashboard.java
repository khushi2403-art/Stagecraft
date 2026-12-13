package com.stagecraft.ui.dashboard;

import com.stagecraft.exception.UnauthorizedAccessException;
import com.stagecraft.model.*;
import com.stagecraft.security.AccessControlManager;
import com.stagecraft.security.Permission;
import com.stagecraft.security.SessionContext;
import com.stagecraft.service.*;
import com.stagecraft.storage.DataContainer;
import com.stagecraft.storage.DataManager;
import com.stagecraft.ui.*;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;
import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class providing shared service wiring, Role-Based Access Control (RBAC)
 * permission guards, persistence actions, and logout behavior for all role dashboards.
 */
public abstract class BaseDashboard implements RoleDashboard {
    protected final User currentUser;
    protected final DataContainer container;

    protected final ProductionService productionService;
    protected final CastService castService;
    protected final CrewService crewService;
    protected final LocationService locationService;
    protected final EquipmentService equipmentService;
    protected final ScheduleService scheduleService;
    protected final BudgetService budgetService;
    protected final ProductionTrackingService trackingService;
    protected final CallSheetService callSheetService;
    protected final CrewTaskService crewTaskService;
    protected final AuditionService auditionService;
    protected final CsvService csvService;

    protected final ProductionMenu productionMenu;
    protected final CastMenu castMenu;
    protected final CrewMenu crewMenu;
    protected final LocationMenu locationMenu;
    protected final EquipmentMenu equipmentMenu;
    protected final ScheduleMenu scheduleMenu;
    protected final BudgetMenu budgetMenu;
    protected final TrackingMenu trackingMenu;
    protected final SimulationMenu simulationMenu;
    protected final CallSheetMenu callSheetMenu;
    protected final CrewTaskMenu crewTaskMenu;
    protected final AuditionMenu auditionMenu;
    protected final CsvMenu csvMenu;

    protected BaseDashboard(User currentUser, DataContainer container) {
        this.currentUser = currentUser;
        this.container = container;

        this.productionService = new ProductionService(container.getProductions());
        this.castService = new CastService(container.getActors());
        this.crewService = new CrewService(container.getCrewMembers());
        this.locationService = new LocationService(container.getLocations());
        this.equipmentService = new EquipmentService(
                container.getEquipment(), container.getMaintenanceRecords());
        this.scheduleService = new ScheduleService(
                container.getScenes(), container.getLocations(), container.getEquipment());
        this.budgetService = new BudgetService(
                container.getExpenses(), container.getProductions());
        this.trackingService = new ProductionTrackingService(
                container.getScenes(), container.getProductions());
        this.callSheetService = new CallSheetService(
                container.getProductions(), container.getScenes(), container.getActors(),
                container.getCrewMembers(), container.getLocations(), container.getEquipment());
        this.crewTaskService = new CrewTaskService(
                container.getCrewTasks(), container.getCrewMembers());
        this.auditionService = new AuditionService(container.getAuditions());
        this.csvService = new CsvService(
                container.getActors(), container.getCrewMembers(),
                container.getExpenses(), container.getEquipment());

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

    @Override
    public User getUser() {
        return currentUser;
    }

    @FunctionalInterface
    protected interface GuardedAction {
        void run() throws UnauthorizedAccessException;
    }

    /**
     * Verifies both the expected Role and specific Permission before executing an action.
     * Catches UnauthorizedAccessException and displays a clear access-denied error.
     */
    protected void executeWithPermission(Permission requiredPermission, GuardedAction action) {
        try {
            if (currentUser.getRole() != getSupportedRole()) {
                throw new UnauthorizedAccessException(
                        "Dashboard Role Mismatch: Expected [" + getSupportedRole().getDisplayName()
                                + "] but active user is [" + currentUser.getRole().getDisplayName() + "].");
            }
            AccessControlManager.requirePermission(requiredPermission);
            action.run();
        } catch (UnauthorizedAccessException e) {
            ConsoleUI.printError("[ACCESS DENIED] " + e.getMessage());
        }
    }

    protected void printRoleHeader(String dashboardTitle) {
        String subtitle = "User: " + currentUser.getName() + " (@" + currentUser.getUsername()
                + ") | Role: " + currentUser.getRole().getDisplayName();
        ConsoleUI.printMenuHeader(dashboardTitle, subtitle);
    }

    protected void handleSaveData() {
        executeWithPermission(Permission.SAVE_DATA, () -> {
            if (DataManager.saveData(container)) {
                ConsoleUI.printSuccess("All changes saved to persistent storage.");
            } else {
                ConsoleUI.printError("Failed to save data.");
            }
        });
    }

    protected void handleLogout() {
        if (InputUtil.readConfirmation("Save changes before logging out?")) {
            handleSaveData();
        }
        String name = currentUser.getName();
        SessionContext.logout();
        ConsoleUI.printSuccess("Logged out '" + name + "'. Returning to Login Screen...");
    }

    protected void printProductionsReadOnlyTable(List<Production> list) {
        if (list.isEmpty()) {
            ConsoleUI.printWarning("No productions found.");
            return;
        }
        String[] headers = {"ID", "Title", "Genre", "Status", "Start Date", "End Date"};
        List<String[]> rows = new ArrayList<>();
        for (Production p : list) {
            rows.add(new String[]{
                    p.getProductionId(),
                    ConsoleUI.truncate(p.getTitle(), 28),
                    p.getGenre(),
                    p.getStatus().name(),
                    p.getStartDate().toString(),
                    p.getEndDate().toString()
            });
        }
        ConsoleUI.printTable(headers, rows);
    }

    protected void printScenesReadOnlyTable(List<Scene> list) {
        if (list.isEmpty()) {
            ConsoleUI.printWarning("No scenes found.");
            return;
        }
        String[] headers = {"ID", "Scene Name", "Movie", "Date", "Time", "Location", "Priority", "Status"};
        List<String[]> rows = new ArrayList<>();
        for (Scene s : list) {
            rows.add(new String[]{
                    s.getSceneId(),
                    ConsoleUI.truncate(s.getSceneName(), 24),
                    s.getProductionId(),
                    s.getShootingDate().toString(),
                    s.getStartTime() + "-" + s.getEndTime(),
                    s.getLocationId() != null ? s.getLocationId() : "N/A",
                    s.getPriority().name(),
                    s.getStatus().name()
            });
        }
        ConsoleUI.printTable(headers, rows);
    }
}
