package com.stagecraft.ui.dashboard;

import com.stagecraft.exception.ProductionNotFoundException;
import com.stagecraft.exception.UnauthorizedAccessException;
import com.stagecraft.model.*;
import com.stagecraft.security.AccessControlManager;
import com.stagecraft.security.Permission;
import com.stagecraft.storage.DataContainer;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Role-based dashboard for ACTOR:
 * View assigned production, assigned scenes, shooting dates & reporting times,
 * daily call sheets, and relevant shooting instructions.
 */
public class ActorDashboard extends BaseDashboard {

    public ActorDashboard(User currentUser, DataContainer container) {
        super(currentUser, container);
    }

    @Override
    public Role getSupportedRole() {
        return Role.ACTOR;
    }

    @Override
    public void display() {
        boolean loggedIn = true;
        while (loggedIn) {
            printRoleHeader("ACTOR DASHBOARD");
            ConsoleUI.printMenuOption(1, "View My Assigned Production & Character Role", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuOption(2, "View My Assigned Scenes", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuOption(3, "View Shooting Dates & Reporting Times");
            ConsoleUI.printMenuOption(4, "View Daily Call Sheet", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuOption(5, "View Relevant Shooting Instructions");
            ConsoleUI.printMenuOption(6, "Test Access Control (Attempt Restricted Financial Access)", ConsoleUI.BRIGHT_MAGENTA);
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(7, "Save Data", ConsoleUI.BRIGHT_GREEN);
            ConsoleUI.printMenuOption(8, "Logout", ConsoleUI.BRIGHT_RED);
            ConsoleUI.printMenuFooter();

            int choice = InputUtil.readInt("Select an option (1-8): ", 1, 8);
            switch (choice) {
                case 1:
                    executeWithPermission(Permission.VIEW_PRODUCTIONS, this::viewMyAssignedProduction);
                    InputUtil.pressEnterToContinue();
                    break;
                case 2:
                    executeWithPermission(Permission.VIEW_SCHEDULE, this::viewMyAssignedScenes);
                    InputUtil.pressEnterToContinue();
                    break;
                case 3:
                    executeWithPermission(Permission.VIEW_SCHEDULE, this::viewShootingDatesAndReportingTimes);
                    InputUtil.pressEnterToContinue();
                    break;
                case 4:
                    executeWithPermission(Permission.VIEW_CALL_SHEET, this::viewMyCallSheet);
                    InputUtil.pressEnterToContinue();
                    break;
                case 5:
                    executeWithPermission(Permission.VIEW_SCHEDULE, this::viewShootingInstructions);
                    InputUtil.pressEnterToContinue();
                    break;
                case 6:
                    executeWithPermission(Permission.VIEW_FINANCIAL_ANALYTICS, budgetMenu::display);
                    InputUtil.pressEnterToContinue();
                    break;
                case 7:
                    handleSaveData();
                    InputUtil.pressEnterToContinue();
                    break;
                case 8:
                    handleLogout();
                    loggedIn = false;
                    break;
            }
        }
    }

    private Actor resolveActorProfile() throws UnauthorizedAccessException {
        String actorId = AccessControlManager.requireLinkedMemberId();
        AccessControlManager.requireActorProfileAccess(actorId);
        Actor actor = castService.getActorById(actorId);
        if (actor == null) {
            throw new UnauthorizedAccessException("Actor profile [" + actorId + "] was not found in Cast records.");
        }
        return actor;
    }

    private void viewMyAssignedProduction() throws UnauthorizedAccessException {
        Actor actor = resolveActorProfile();
        ConsoleUI.printSectionTitle("My Assigned Production");

        String prodId = actor.getAssignedProductionId();
        if (prodId == null || prodId.trim().isEmpty()) {
            ConsoleUI.printWarning("You are not currently assigned to any production.");
            return;
        }
        try {
            Production prod = productionService.getProductionById(prodId);
            ConsoleUI.printSummaryBox("ACTOR CASTING ASSIGNMENT", new String[][]{
                    {"Actor Name", actor.getName() + " (" + actor.getMemberId() + ")", ConsoleUI.BRIGHT_WHITE},
                    {"Character / Role", actor.getCharacterName(), ConsoleUI.BRIGHT_GREEN},
                    {"Assigned Movie", prod.getTitle() + " (" + prod.getProductionId() + ")", ConsoleUI.BRIGHT_CYAN},
                    {"Genre", prod.getGenre(), ConsoleUI.BRIGHT_WHITE},
                    {"Production Status", prod.getStatus().name(), ConsoleUI.BRIGHT_YELLOW},
                    {"Shoot Window", prod.getStartDate() + " to " + prod.getEndDate(), ConsoleUI.BRIGHT_WHITE},
                    {"Your Duties", actor.getResponsibilities(), ConsoleUI.CYAN}
            });
        } catch (ProductionNotFoundException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void viewMyAssignedScenes() throws UnauthorizedAccessException {
        Actor actor = resolveActorProfile();
        String prodId = actor.getAssignedProductionId();
        ConsoleUI.printSectionTitle("My Assigned Scenes (" + (prodId != null ? prodId : "Unassigned") + ")");

        if (prodId == null) {
            ConsoleUI.printWarning("No production assigned to your profile.");
            return;
        }
        List<Scene> scenes = scheduleService.getScenesByProduction(prodId).stream()
                .sorted(Comparator.comparing(Scene::getShootingDate).thenComparing(Scene::getStartTime))
                .collect(Collectors.toList());
        printScenesReadOnlyTable(scenes);
    }

    private void viewShootingDatesAndReportingTimes() throws UnauthorizedAccessException {
        Actor actor = resolveActorProfile();
        String prodId = actor.getAssignedProductionId();
        ConsoleUI.printSectionTitle("Shooting Dates & Call Reporting Times");

        if (prodId == null) {
            ConsoleUI.printWarning("No production assigned to your profile.");
            return;
        }
        List<Scene> scenes = scheduleService.getScenesByProduction(prodId).stream()
                .sorted(Comparator.comparing(Scene::getShootingDate).thenComparing(Scene::getStartTime))
                .collect(Collectors.toList());

        if (scenes.isEmpty()) {
            ConsoleUI.printWarning("No shooting dates scheduled yet.");
            return;
        }

        String[] headers = {"Shooting Date", "Actor Reporting Time", "Scene Start - End", "Scene ID", "Scene Heading", "Location"};
        List<String[]> rows = new ArrayList<>();
        for (Scene s : scenes) {
            Location loc = (s.getLocationId() != null) ? locationService.getLocationById(s.getLocationId()) : null;
            String locDisplay = (loc != null) ? loc.getName() : (s.getLocationId() != null ? s.getLocationId() : "TBD");
            rows.add(new String[]{
                    s.getShootingDate().toString(),
                    s.getStartTime().minusHours(1).toString() + " (1 hr prior)",
                    s.getStartTime() + " - " + s.getEndTime(),
                    s.getSceneId(),
                    ConsoleUI.truncate(s.getSceneName(), 24),
                    ConsoleUI.truncate(locDisplay, 24)
            });
        }
        ConsoleUI.printTable(headers, rows);
    }

    private void viewMyCallSheet() throws UnauthorizedAccessException {
        Actor actor = resolveActorProfile();
        String prodId = actor.getAssignedProductionId();
        if (prodId == null) {
            ConsoleUI.printWarning("You have no assigned production for call sheets.");
            return;
        }
        ConsoleUI.printSectionTitle("Daily Call Sheet for " + prodId);
        LocalDate date = InputUtil.readLocalDate("Enter Shooting Date (e.g., 2026-12-10)");
        try {
            String sheet = callSheetService.generateCallSheet(prodId, date, "", "");
            System.out.println("\n" + ConsoleUI.BRIGHT_WHITE + sheet + ConsoleUI.RESET);
        } catch (ProductionNotFoundException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void viewShootingInstructions() throws UnauthorizedAccessException {
        Actor actor = resolveActorProfile();
        String prodId = actor.getAssignedProductionId();
        ConsoleUI.printSectionTitle("Set & Shooting Instructions for " + actor.getCharacterName());

        if (prodId == null) {
            ConsoleUI.printWarning("No production assigned.");
            return;
        }
        List<Scene> scenes = scheduleService.getScenesByProduction(prodId).stream()
                .sorted(Comparator.comparing(Scene::getShootingDate).thenComparing(Scene::getStartTime))
                .collect(Collectors.toList());

        if (scenes.isEmpty()) {
            ConsoleUI.printWarning("No scheduled scenes found.");
            return;
        }

        for (Scene s : scenes) {
            Location loc = (s.getLocationId() != null) ? locationService.getLocationById(s.getLocationId()) : null;
            String address = (loc != null) ? loc.getName() + " (" + loc.getAddress() + ")" : "Studio Set TBD";
            ConsoleUI.printSummaryBox("SCENE BRIEF: " + s.getSceneId() + " - " + s.getSceneName(), new String[][]{
                    {"Shooting Date", s.getShootingDate().toString(), ConsoleUI.BRIGHT_CYAN},
                    {"Reporting Time", s.getStartTime().minusHours(1).toString() + " (Hair/Makeup/Wardrobe)", ConsoleUI.BRIGHT_YELLOW},
                    {"Filming Window", s.getStartTime() + " to " + s.getEndTime(), ConsoleUI.BRIGHT_WHITE},
                    {"Set Location", address, ConsoleUI.BRIGHT_GREEN},
                    {"Priority / Status", s.getPriority() + " | " + s.getStatus(), ConsoleUI.BRIGHT_MAGENTA},
                    {"Instructions", "Report to basecamp 60 mins early with script sides; attend stunt/safety walkthrough.", ConsoleUI.WHITE}
            });
        }
    }
}
