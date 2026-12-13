package com.stagecraft.ui;

import com.stagecraft.exception.ProductionNotFoundException;
import com.stagecraft.model.Scene;
import com.stagecraft.service.ProductionTrackingService;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;
import java.util.ArrayList;
import java.util.List;

/**
 * Console submenu for monitoring shooting scene completion and overall production progress.
 */
public class TrackingMenu {
    private final ProductionTrackingService trackingService;

    public TrackingMenu(ProductionTrackingService trackingService) {
        this.trackingService = trackingService;
    }

    public void display() {
        boolean back = false;
        while (!back) {
            ConsoleUI.printMenuHeader("PRODUCTION TRACKING", "Scene Completion & Progress Metrics");
            ConsoleUI.printMenuOption(1, "Mark Scene as Completed");
            ConsoleUI.printMenuOption(2, "View Completed Scenes");
            ConsoleUI.printMenuOption(3, "View Pending Scenes");
            ConsoleUI.printMenuOption(4, "View Production Progress Summary");
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(5, "Return to Main Menu", ConsoleUI.BRIGHT_YELLOW);
            ConsoleUI.printMenuFooter();

            int choice = InputUtil.readInt("Select an option (1-5): ", 1, 5);
            switch (choice) {
                case 1:
                    markSceneCompleted();
                    InputUtil.pressEnterToContinue();
                    break;
                case 2:
                    viewCompletedScenes();
                    InputUtil.pressEnterToContinue();
                    break;
                case 3:
                    viewPendingScenes();
                    InputUtil.pressEnterToContinue();
                    break;
                case 4:
                    viewProgressSummary();
                    InputUtil.pressEnterToContinue();
                    break;
                case 5:
                    back = true;
                    break;
            }
        }
    }

    private void markSceneCompleted() {
        ConsoleUI.printSectionTitle("Mark Scene as Completed");
        String sceneId = InputUtil.readString("Enter Scene ID: ");
        if (trackingService.markSceneCompleted(sceneId)) {
            ConsoleUI.printSuccess("Scene '" + sceneId + "' marked as COMPLETED.");
        } else {
            ConsoleUI.printError("Scene ID not found.");
        }
    }

    private void viewCompletedScenes() {
        ConsoleUI.printSectionTitle("Completed Scenes");
        String prodId = InputUtil.readString("Enter Production ID (or 'ALL'): ");
        if ("ALL".equalsIgnoreCase(prodId)) prodId = null;

        List<Scene> list = trackingService.getCompletedScenes(prodId);
        if (list.isEmpty()) {
            ConsoleUI.printWarning("No completed scenes found.");
            return;
        }
        printTrackingTable(list);
    }

    private void viewPendingScenes() {
        ConsoleUI.printSectionTitle("Pending Scenes");
        String prodId = InputUtil.readString("Enter Production ID (or 'ALL'): ");
        if ("ALL".equalsIgnoreCase(prodId)) prodId = null;

        List<Scene> list = trackingService.getPendingScenes(prodId);
        if (list.isEmpty()) {
            ConsoleUI.printWarning("No pending scenes found.");
            return;
        }
        printTrackingTable(list);
    }

    private void viewProgressSummary() {
        ConsoleUI.printSectionTitle("Production Progress Summary");
        String prodId = InputUtil.readString("Enter Production ID: ");
        try {
            // Validates production existence via ProductionTrackingService
            trackingService.generateProgressReport(prodId);

            int completed = trackingService.getCompletedScenes(prodId).size();
            int pending = trackingService.getPendingScenes(prodId).size();
            int total = completed + pending;
            double percentage = trackingService.calculateCompletionPercentage(prodId);

            ConsoleUI.printSummaryBox("PROGRESS SUMMARY: " + prodId.toUpperCase(), new String[][]{
                    {"Total Scenes", String.valueOf(total), ConsoleUI.BRIGHT_WHITE},
                    {"Completed Scenes", String.valueOf(completed), ConsoleUI.BRIGHT_GREEN},
                    {"Pending Scenes", String.valueOf(pending), ConsoleUI.BRIGHT_YELLOW},
                    {"Completion Rate", buildProgressBar(percentage), percentage >= 100.0 ? ConsoleUI.BRIGHT_GREEN : ConsoleUI.BRIGHT_CYAN}
            });
        } catch (ProductionNotFoundException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private String buildProgressBar(double percentage) {
        int width = 20;
        int filled = (int) Math.round((percentage / 100.0) * width);
        filled = Math.max(0, Math.min(width, filled));
        return "[" + ConsoleUI.repeat('#', filled) + ConsoleUI.repeat('-', width - filled) + "] " + String.format("%.1f%%", percentage);
    }

    private void printTrackingTable(List<Scene> list) {
        String[] headers = {"ID", "Scene Name", "Movie", "Date", "Time", "Location", "Status"};
        List<String[]> rows = new ArrayList<>();
        for (Scene s : list) {
            rows.add(new String[]{
                    s.getSceneId(),
                    ConsoleUI.truncate(s.getSceneName(), 28),
                    s.getProductionId(),
                    s.getShootingDate().toString(),
                    s.getStartTime() + "-" + s.getEndTime(),
                    s.getLocationId() != null ? s.getLocationId() : "N/A",
                    s.getStatus().name()
            });
        }
        ConsoleUI.printTable(headers, rows);
    }
}
