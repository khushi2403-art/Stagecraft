package com.stagecraft.ui;

import com.stagecraft.model.CrewTask;
import com.stagecraft.model.PriorityLevel;
import com.stagecraft.model.TaskStatus;
import com.stagecraft.service.CrewTaskService;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Console submenu for managing crew task creation, assignment, priority, status, and overdue alerts.
 */
public class CrewTaskMenu {
    private final CrewTaskService crewTaskService;

    public CrewTaskMenu(CrewTaskService crewTaskService) {
        this.crewTaskService = crewTaskService;
    }

    public void display() {
        boolean back = false;
        while (!back) {
            ConsoleUI.printMenuHeader("CREW TASK MANAGEMENT", "Assignments, Priorities, Deadlines & Overdue Tracking");
            ConsoleUI.printMenuOption(1, "Create & Assign New Task");
            ConsoleUI.printMenuOption(2, "Update Task Status (Pending / In Progress / Completed)");
            ConsoleUI.printMenuOption(3, "View All Tasks (Sorted by Priority & Deadline)");
            ConsoleUI.printMenuOption(4, "View Tasks Assigned to a Crew Member");
            ConsoleUI.printMenuOption(5, "View Pending & In-Progress Tasks");
            ConsoleUI.printMenuOption(6, "View Completed Tasks");
            ConsoleUI.printMenuOption(7, "Display Overdue Tasks", ConsoleUI.BRIGHT_RED);
            ConsoleUI.printMenuOption(8, "Delete Task");
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(9, "Return to Previous Menu", ConsoleUI.BRIGHT_YELLOW);
            ConsoleUI.printMenuFooter();

            int choice = InputUtil.readInt("Select an option (1-9): ", 1, 9);
            switch (choice) {
                case 1:
                    createTask();
                    InputUtil.pressEnterToContinue();
                    break;
                case 2:
                    updateTaskStatus();
                    InputUtil.pressEnterToContinue();
                    break;
                case 3:
                    viewAllTasks();
                    InputUtil.pressEnterToContinue();
                    break;
                case 4:
                    viewTasksByCrew();
                    InputUtil.pressEnterToContinue();
                    break;
                case 5:
                    viewPendingTasks();
                    InputUtil.pressEnterToContinue();
                    break;
                case 6:
                    viewCompletedTasks();
                    InputUtil.pressEnterToContinue();
                    break;
                case 7:
                    viewOverdueTasks();
                    InputUtil.pressEnterToContinue();
                    break;
                case 8:
                    deleteTask();
                    InputUtil.pressEnterToContinue();
                    break;
                case 9:
                    back = true;
                    break;
            }
        }
    }

    private void createTask() {
        ConsoleUI.printSectionTitle("Create & Assign Crew Task");
        String taskId = InputUtil.readString("Enter Task ID (e.g., TSK-04): ");
        String title = InputUtil.readString("Enter Task Title: ");
        String description = InputUtil.readString("Enter Task Description: ");
        String crewId = InputUtil.readString("Enter Crew Member ID (e.g., CRW-02): ");
        String prodId = InputUtil.readOptionalString("Enter Production ID (optional)", "PRD-101");

        ConsoleUI.printInfo("Select Priority: 1. HIGH | 2. MEDIUM | 3. LOW");
        int pChoice = InputUtil.readInt("Priority (1-3): ", 1, 3);
        PriorityLevel priority = PriorityLevel.values()[pChoice - 1];

        LocalDate deadline = InputUtil.readLocalDate("Enter Task Deadline");

        try {
            crewTaskService.createAndAssignTask(taskId, title, description, crewId, prodId, priority, deadline);
            ConsoleUI.printSuccess("Task '" + title + "' assigned to crew member [" + crewId + "]!");
        } catch (IllegalArgumentException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void updateTaskStatus() {
        ConsoleUI.printSectionTitle("Update Task Status");
        String taskId = InputUtil.readString("Enter Task ID: ");
        CrewTask existing = crewTaskService.getTaskById(taskId);
        if (existing == null) {
            ConsoleUI.printError("Task ID '" + taskId + "' not found.");
            return;
        }
        ConsoleUI.printInfo("Current Status: " + existing.getStatus());
        ConsoleUI.printInfo("Select New Status: 1. PENDING | 2. IN_PROGRESS | 3. COMPLETED");
        int sChoice = InputUtil.readInt("Choice (1-3): ", 1, 3);
        TaskStatus newStatus = TaskStatus.values()[sChoice - 1];

        if (crewTaskService.updateTaskStatus(taskId, newStatus)) {
            ConsoleUI.printSuccess("Task '" + taskId + "' updated to " + newStatus + ".");
        }
    }

    private void viewAllTasks() {
        ConsoleUI.printSectionTitle("All Crew Tasks (Priority Order)");
        List<CrewTask> tasks = crewTaskService.getAllTasksSortedByPriority();
        if (tasks.isEmpty()) {
            ConsoleUI.printWarning("No crew tasks found.");
            return;
        }
        printTasksTable(tasks);
    }

    private void viewTasksByCrew() {
        ConsoleUI.printSectionTitle("Tasks by Crew Member");
        String crewId = InputUtil.readString("Enter Crew Member ID (e.g., CRW-02): ");
        List<CrewTask> tasks = crewTaskService.getTasksByCrewMember(crewId);
        if (tasks.isEmpty()) {
            ConsoleUI.printWarning("No tasks assigned to crew member '" + crewId + "'.");
            return;
        }
        printTasksTable(tasks);
    }

    private void viewPendingTasks() {
        ConsoleUI.printSectionTitle("Pending & In-Progress Tasks");
        List<CrewTask> active = new ArrayList<>();
        active.addAll(crewTaskService.getTasksByStatus(TaskStatus.PENDING));
        active.addAll(crewTaskService.getTasksByStatus(TaskStatus.IN_PROGRESS));
        if (active.isEmpty()) {
            ConsoleUI.printWarning("No pending or in-progress tasks.");
            return;
        }
        printTasksTable(active);
    }

    private void viewCompletedTasks() {
        ConsoleUI.printSectionTitle("Completed Tasks");
        List<CrewTask> completed = crewTaskService.getTasksByStatus(TaskStatus.COMPLETED);
        if (completed.isEmpty()) {
            ConsoleUI.printWarning("No completed tasks recorded yet.");
            return;
        }
        printTasksTable(completed);
    }

    private void viewOverdueTasks() {
        ConsoleUI.printSectionTitle("Overdue Crew Tasks");
        List<CrewTask> overdue = crewTaskService.getOverdueTasks();
        if (overdue.isEmpty()) {
            ConsoleUI.printSuccess("No overdue tasks! All crew deadlines are on track.");
            return;
        }
        ConsoleUI.printWarning("Found " + overdue.size() + " overdue task(s) requiring immediate attention:");
        printTasksTable(overdue);
    }

    private void deleteTask() {
        ConsoleUI.printSectionTitle("Delete Task");
        String taskId = InputUtil.readString("Enter Task ID to delete: ");
        if (InputUtil.readConfirmation("Delete this task permanently?")) {
            if (crewTaskService.deleteTask(taskId)) {
                ConsoleUI.printSuccess("Task deleted.");
            } else {
                ConsoleUI.printError("Task ID not found.");
            }
        }
    }

    private void printTasksTable(List<CrewTask> list) {
        String[] headers = {"ID", "Title", "Crew ID", "Movie", "Priority", "Deadline", "Status", "Alert"};
        List<String[]> rows = new ArrayList<>();
        for (CrewTask t : list) {
            rows.add(new String[]{
                    t.getTaskId(),
                    ConsoleUI.truncate(t.getTitle(), 24),
                    t.getAssignedCrewId(),
                    t.getProductionId() != null ? t.getProductionId() : "N/A",
                    t.getPriority().name(),
                    t.getDeadline() != null ? t.getDeadline().toString() : "N/A",
                    t.getStatus().name(),
                    t.isOverdue() ? "OVERDUE" : "OK"
            });
        }
        ConsoleUI.printTable(headers, rows);
    }
}
