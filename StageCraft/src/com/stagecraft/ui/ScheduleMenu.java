package com.stagecraft.ui;

import com.stagecraft.exception.EquipmentUnavailableException;
import com.stagecraft.exception.SchedulingConflictException;
import com.stagecraft.model.PriorityLevel;
import com.stagecraft.model.Scene;
import com.stagecraft.service.ScheduleService;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Console submenu for creating scenes, inspecting chronological schedules (TreeMap),
 * and intelligent PriorityQueue-based shooting schedule management.
 */
public class ScheduleMenu {
    private final ScheduleService scheduleService;

    public ScheduleMenu(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    public void display() {
        boolean back = false;
        while (!back) {
            ConsoleUI.printMenuHeader("SHOOTING SCHEDULE & PRIORITY", "TreeMap Timeline, PriorityQueue & Conflict Checks");
            ConsoleUI.printMenuOption(1, "Schedule New Scene (With Priority & Deadline)");
            ConsoleUI.printMenuOption(2, "View All Scenes");
            ConsoleUI.printMenuOption(3, "View Chronological Schedule (TreeMap)");
            ConsoleUI.printMenuOption(4, "View Prioritized Schedule (PriorityQueue)", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuOption(5, "Display Next Scenes to Film", ConsoleUI.BRIGHT_GREEN);
            ConsoleUI.printMenuOption(6, "Identify Delayed Scenes", ConsoleUI.BRIGHT_RED);
            ConsoleUI.printMenuOption(7, "Update Scene Priority & Deadline", ConsoleUI.BRIGHT_MAGENTA);
            ConsoleUI.printMenuOption(8, "View Scenes for a Specific Production");
            ConsoleUI.printMenuOption(9, "Delete Scene");
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(10, "Return to Main Menu", ConsoleUI.BRIGHT_YELLOW);
            ConsoleUI.printMenuFooter();

            int choice = InputUtil.readInt("Select an option (1-10): ", 1, 10);
            switch (choice) {
                case 1:
                    scheduleScene();
                    InputUtil.pressEnterToContinue();
                    break;
                case 2:
                    viewAllScenes();
                    InputUtil.pressEnterToContinue();
                    break;
                case 3:
                    viewChronologicalSchedule();
                    InputUtil.pressEnterToContinue();
                    break;
                case 4:
                    viewPrioritizedSchedule();
                    InputUtil.pressEnterToContinue();
                    break;
                case 5:
                    viewNextScenesToFilm();
                    InputUtil.pressEnterToContinue();
                    break;
                case 6:
                    viewDelayedScenes();
                    InputUtil.pressEnterToContinue();
                    break;
                case 7:
                    updateScenePriority();
                    InputUtil.pressEnterToContinue();
                    break;
                case 8:
                    viewScenesByProduction();
                    InputUtil.pressEnterToContinue();
                    break;
                case 9:
                    deleteScene();
                    InputUtil.pressEnterToContinue();
                    break;
                case 10:
                    back = true;
                    break;
            }
        }
    }

    private void scheduleScene() {
        ConsoleUI.printSectionTitle("Schedule New Scene");
        String sceneId = InputUtil.readString("Enter Scene ID (e.g., SCN-05): ");
        String name = InputUtil.readString("Enter Scene Name / Heading: ");
        String prodId = InputUtil.readString("Enter Production ID (e.g., PRD-101): ");
        LocalDate date = InputUtil.readLocalDate("Enter Shooting Date");
        LocalTime start = InputUtil.readLocalTime("Enter Start Time");
        LocalTime end = InputUtil.readLocalTime("Enter End Time");
        String locId = InputUtil.readString("Enter Location ID (e.g., LOC-01): ");

        ConsoleUI.printInfo("Select Scene Priority: 1. HIGH | 2. MEDIUM | 3. LOW");
        int pChoice = InputUtil.readInt("Priority (1-3): ", 1, 3);
        PriorityLevel priority = PriorityLevel.values()[pChoice - 1];
        LocalDate deadline = InputUtil.readLocalDate("Enter Scene Completion Deadline");

        Scene scene = new Scene(sceneId, name, prodId, date, start, end, locId, priority, deadline);

        ConsoleUI.printInfo("Add required equipment IDs (enter 'DONE' to finish):");
        while (true) {
            String eqId = InputUtil.readString("Equipment ID (or DONE): ");
            if ("DONE".equalsIgnoreCase(eqId))
                break;
            scene.addEquipment(eqId);
        }

        try {
            scheduleService.scheduleScene(scene);
            ConsoleUI.printSuccess("Scene '" + name + "' scheduled with priority " + priority + " and zero conflicts!");
        } catch (SchedulingConflictException | EquipmentUnavailableException e) {
            ConsoleUI.printError("[SCHEDULING] " + e.getMessage());
        } catch (IllegalArgumentException e) {
            ConsoleUI.printError("[INPUT] " + e.getMessage());
        }
    }

    private void viewAllScenes() {
        ConsoleUI.printSectionTitle("All Scheduled Scenes");
        List<Scene> list = scheduleService.getAllScenes();
        if (list.isEmpty()) {
            ConsoleUI.printWarning("No scenes currently scheduled.");
            return;
        }
        printScenesTable(list);
    }

    private void viewChronologicalSchedule() {
        ConsoleUI.printSectionTitle("Chronological Schedule (TreeMap by Date)");
        String prodId = InputUtil.readOptionalString("Filter by Production ID (or leave blank for all)", "");
        TreeMap<LocalDate, List<Scene>> schedule = scheduleService.getChronologicalSchedule(prodId);

        if (schedule.isEmpty()) {
            ConsoleUI.printWarning("No scenes found for the selected filter.");
            return;
        }

        for (Map.Entry<LocalDate, List<Scene>> entry : schedule.entrySet()) {
            System.out.println("\n" + ConsoleUI.BOLD + ConsoleUI.BRIGHT_MAGENTA
                    + ">>> Shooting Date: " + entry.getKey()
                    + " (" + entry.getValue().size() + " scene(s)) <<<" + ConsoleUI.RESET);
            String[] headers = { "Time Slot", "ID", "Scene Name", "Priority", "Location", "Equipment", "Status" };
            List<String[]> rows = new ArrayList<>();
            for (Scene s : entry.getValue()) {
                rows.add(new String[] {
                        s.getStartTime() + " - " + s.getEndTime(),
                        s.getSceneId(),
                        ConsoleUI.truncate(s.getSceneName(), 24),
                        s.getPriority().name(),
                        s.getLocationId() != null ? s.getLocationId() : "N/A",
                        String.join(", ", s.getRequiredEquipmentIds()),
                        s.getStatus().name()
                });
            }
            ConsoleUI.printTable(headers, rows);
        }
    }

    private void viewPrioritizedSchedule() {
        ConsoleUI.printSectionTitle("Prioritized Schedule (PriorityQueue: Priority -> Deadline -> Date)");
        String prodId = InputUtil.readOptionalString("Filter by Production ID (leave blank for all)", "");
        List<Scene> prioritized = scheduleService.getPrioritizedScenes(prodId);
        if (prioritized.isEmpty()) {
            ConsoleUI.printWarning("No scenes found.");
            return;
        }
        printScenesTable(prioritized);
    }

    private void viewNextScenesToFilm() {
        ConsoleUI.printSectionTitle("Next Scenes to Be Filmed");
        String prodId = InputUtil.readOptionalString("Filter by Production ID (leave blank for all)", "");
        int count = InputUtil.readInt("How many upcoming scenes to display? (1-20): ", 1, 20);
        List<Scene> next = scheduleService.getNextScenesToFilm(prodId, count);
        if (next.isEmpty()) {
            ConsoleUI.printWarning("No pending scenes remaining to be filmed.");
            return;
        }
        printScenesTable(next);
    }

    private void viewDelayedScenes() {
        ConsoleUI.printSectionTitle("Delayed Scenes Alert");
        String prodId = InputUtil.readOptionalString("Filter by Production ID (leave blank for all)", "");
        List<Scene> delayed = scheduleService.getDelayedScenes(prodId);
        if (delayed.isEmpty()) {
            ConsoleUI.printSuccess("No delayed scenes! Filming is on schedule.");
            return;
        }
        ConsoleUI.printWarning("Found " + delayed.size() + " delayed scene(s) past shooting date or deadline:");
        printScenesTable(delayed);
    }

    private void updateScenePriority() {
        ConsoleUI.printSectionTitle("Update Scene Priority & Deadline");
        String sceneId = InputUtil.readString("Enter Scene ID: ");
        Scene existing = scheduleService.getSceneById(sceneId);
        if (existing == null) {
            ConsoleUI.printError("Scene ID '" + sceneId + "' not found.");
            return;
        }
        ConsoleUI.printInfo("Current Priority: " + existing.getPriority() + " | Current Deadline: " + existing.getDeadline());
        ConsoleUI.printInfo("Select New Priority: 1. HIGH | 2. MEDIUM | 3. LOW");
        int pChoice = InputUtil.readInt("Priority (1-3): ", 1, 3);
        PriorityLevel priority = PriorityLevel.values()[pChoice - 1];
        LocalDate deadline = InputUtil.readLocalDate("Enter New Deadline");

        if (scheduleService.updateScenePriority(sceneId, priority, deadline)) {
            ConsoleUI.printSuccess("Scene [" + sceneId + "] updated to Priority=" + priority + ", Deadline=" + deadline + ".");
        }
    }

    private void viewScenesByProduction() {
        ConsoleUI.printSectionTitle("View Scenes by Production");
        String prodId = InputUtil.readString("Enter Production ID: ");
        List<Scene> list = scheduleService.getScenesByProduction(prodId);
        if (list.isEmpty()) {
            ConsoleUI.printWarning("No scenes found for production '" + prodId + "'.");
            return;
        }
        printScenesTable(list);
    }

    private void deleteScene() {
        ConsoleUI.printSectionTitle("Delete Scene");
        String id = InputUtil.readString("Enter Scene ID to delete: ");
        if (InputUtil.readConfirmation("Delete this scene permanently?")) {
            if (scheduleService.deleteScene(id)) {
                ConsoleUI.printSuccess("Scene deleted.");
            } else {
                ConsoleUI.printError("Scene ID not found.");
            }
        }
    }

    private void printScenesTable(List<Scene> list) {
        String[] headers = { "ID", "Scene Name", "Movie", "Date", "Deadline", "Priority", "Location", "Status", "Flag" };
        List<String[]> rows = new ArrayList<>();
        for (Scene s : list) {
            rows.add(new String[] {
                    s.getSceneId(),
                    ConsoleUI.truncate(s.getSceneName(), 22),
                    s.getProductionId(),
                    s.getShootingDate().toString(),
                    s.getDeadline() != null ? s.getDeadline().toString() : "N/A",
                    s.getPriority().name(),
                    s.getLocationId() != null ? s.getLocationId() : "N/A",
                    s.getStatus().name(),
                    s.isDelayed() ? "DELAYED" : "OK"
            });
        }
        ConsoleUI.printTable(headers, rows);
    }
}
