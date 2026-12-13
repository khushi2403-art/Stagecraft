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
import java.util.List;

/**
 * Role-based dashboard for CREW_MEMBER:
 * View own assigned tasks, priorities, deadlines, update own task status
 * (with strict row-level ownership validation), view production/shooting info, and view call sheets.
 */
public class CrewMemberDashboard extends BaseDashboard {

    public CrewMemberDashboard(User currentUser, DataContainer container) {
        super(currentUser, container);
    }

    @Override
    public Role getSupportedRole() {
        return Role.CREW_MEMBER;
    }

    @Override
    public void display() {
        boolean loggedIn = true;
        while (loggedIn) {
            printRoleHeader("CREW MEMBER DASHBOARD");
            ConsoleUI.printMenuOption(1, "View My Assigned Tasks, Priorities & Deadlines", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuOption(2, "Update My Task Status", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuOption(3, "View Production & Shooting Schedule Info");
            ConsoleUI.printMenuOption(4, "View Daily Call Sheet");
            ConsoleUI.printMenuOption(5, "Test Access Control (Attempt Restricted Action)", ConsoleUI.BRIGHT_MAGENTA);
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(6, "Save Data", ConsoleUI.BRIGHT_GREEN);
            ConsoleUI.printMenuOption(7, "Logout", ConsoleUI.BRIGHT_RED);
            ConsoleUI.printMenuFooter();

            int choice = InputUtil.readInt("Select an option (1-7): ", 1, 7);
            switch (choice) {
                case 1:
                    executeWithPermission(Permission.VIEW_OWN_TASKS, this::viewMyTasks);
                    InputUtil.pressEnterToContinue();
                    break;
                case 2:
                    executeWithPermission(Permission.UPDATE_OWN_TASK_STATUS, this::updateMyTaskStatus);
                    InputUtil.pressEnterToContinue();
                    break;
                case 3:
                    executeWithPermission(Permission.VIEW_SCHEDULE, this::viewProductionAndShootingInfo);
                    InputUtil.pressEnterToContinue();
                    break;
                case 4:
                    executeWithPermission(Permission.VIEW_CALL_SHEET, this::viewCallSheet);
                    InputUtil.pressEnterToContinue();
                    break;
                case 5:
                    executeWithPermission(Permission.MANAGE_ALL_TASKS, crewTaskMenu::display);
                    InputUtil.pressEnterToContinue();
                    break;
                case 6:
                    handleSaveData();
                    InputUtil.pressEnterToContinue();
                    break;
                case 7:
                    handleLogout();
                    loggedIn = false;
                    break;
            }
        }
    }

    private void viewMyTasks() throws UnauthorizedAccessException {
        String crewId = AccessControlManager.requireLinkedMemberId();
        CrewMember profile = crewService.getCrewMemberById(crewId);
        if (profile != null) {
            ConsoleUI.printInfo("Crew Profile: " + profile.getName() + " (" + profile.getClass().getSimpleName()
                    + " | Dept: " + profile.getDepartment() + ")");
        }

        ConsoleUI.printSectionTitle("My Assigned Tasks (" + crewId + ")");
        List<CrewTask> myTasks = crewTaskService.getTasksByCrewMember(crewId);
        if (myTasks.isEmpty()) {
            ConsoleUI.printWarning("You have no tasks assigned right now.");
            return;
        }

        String[] headers = {"Task ID", "Title", "Description", "Priority", "Deadline", "Status", "Alert"};
        List<String[]> rows = new ArrayList<>();
        for (CrewTask t : myTasks) {
            rows.add(new String[]{
                    t.getTaskId(),
                    ConsoleUI.truncate(t.getTitle(), 22),
                    ConsoleUI.truncate(t.getDescription(), 28),
                    t.getPriority().name(),
                    t.getDeadline() != null ? t.getDeadline().toString() : "N/A",
                    t.getStatus().name(),
                    t.isOverdue() ? "OVERDUE" : "OK"
            });
        }
        ConsoleUI.printTable(headers, rows);
    }

    private void updateMyTaskStatus() throws UnauthorizedAccessException {
        AccessControlManager.requireLinkedMemberId();
        ConsoleUI.printSectionTitle("Update My Task Status");
        String taskId = InputUtil.readString("Enter Your Task ID (e.g., TSK-01): ");
        CrewTask task = crewTaskService.getTaskById(taskId);
        if (task == null) {
            ConsoleUI.printError("Task ID '" + taskId + "' does not exist.");
            return;
        }

        // Row-level security check: prevents accessing or updating another user's private task!
        AccessControlManager.requireTaskAccess(task);

        ConsoleUI.printInfo("Task: " + task.getTitle() + " | Current Status: " + task.getStatus());
        ConsoleUI.printInfo("Select New Status: 1. PENDING | 2. IN_PROGRESS | 3. COMPLETED");
        int sChoice = InputUtil.readInt("Choice (1-3): ", 1, 3);
        TaskStatus newStatus = TaskStatus.values()[sChoice - 1];

        if (crewTaskService.updateTaskStatus(taskId, newStatus)) {
            ConsoleUI.printSuccess("Your task [" + taskId + "] is now marked " + newStatus + ".");
        }
    }

    private void viewProductionAndShootingInfo() {
        ConsoleUI.printSectionTitle("Active Productions");
        printProductionsReadOnlyTable(productionService.getAllProductions());

        ConsoleUI.printSectionTitle("Upcoming Shooting Schedule");
        printScenesReadOnlyTable(scheduleService.getPrioritizedScenes(null));
    }

    private void viewCallSheet() {
        ConsoleUI.printSectionTitle("View Daily Call Sheet");
        String prodId = InputUtil.readString("Enter Production ID (e.g., PRD-101): ");
        LocalDate date = InputUtil.readLocalDate("Enter Shooting Date (e.g., 2026-12-10)");
        try {
            String sheet = callSheetService.generateCallSheet(prodId, date, "", "");
            System.out.println("\n" + ConsoleUI.BRIGHT_WHITE + sheet + ConsoleUI.RESET);
        } catch (ProductionNotFoundException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }
}
