package com.stagecraft.ui;

import com.stagecraft.exception.ProductionNotFoundException;
import com.stagecraft.service.CallSheetService;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Console submenu for generating and exporting daily film production call sheets.
 */
public class CallSheetMenu {
    private final CallSheetService callSheetService;

    public CallSheetMenu(CallSheetService callSheetService) {
        this.callSheetService = callSheetService;
    }

    public void display() {
        boolean back = false;
        while (!back) {
            ConsoleUI.printMenuHeader("CALL SHEET GENERATOR", "Daily Shoot Reporting & Crew/Cast Call");
            ConsoleUI.printMenuOption(1, "Generate Daily Call Sheet (Console + Optional File)");
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(2, "Return to Main Menu", ConsoleUI.BRIGHT_YELLOW);
            ConsoleUI.printMenuFooter();

            int choice = InputUtil.readInt("Select an option (1-2): ", 1, 2);
            switch (choice) {
                case 1:
                    generateCallSheet();
                    InputUtil.pressEnterToContinue();
                    break;
                case 2:
                    back = true;
                    break;
            }
        }
    }

    private void generateCallSheet() {
        ConsoleUI.printSectionTitle("Generate Production Call Sheet");
        String prodId = InputUtil.readString("Enter Production ID (e.g., PRD-101): ");
        LocalDate date = InputUtil.readLocalDate("Enter Shooting Date (e.g., 2026-12-10)");
        String reportingTime = InputUtil.readOptionalString(
                "Enter Reporting Time (HH:mm, leave blank for auto 1hr before first shot)", "");
        String instructions = InputUtil.readOptionalString(
                "Enter Special Instructions (leave blank for standard briefing)", "");

        try {
            String callSheet = callSheetService.generateCallSheet(prodId, date, reportingTime, instructions);
            System.out.println("\n" + ConsoleUI.BRIGHT_WHITE + callSheet + ConsoleUI.RESET);

            if (InputUtil.readConfirmation("Export this call sheet to a text file?")) {
                String defaultPath = "exports/callsheet_" + prodId + "_" + date + ".txt";
                String filePath = InputUtil.readOptionalString("Enter export file path", defaultPath);
                callSheetService.exportCallSheetToFile(callSheet, filePath);
                ConsoleUI.printSuccess("Call sheet exported to: " + filePath);
            }
        } catch (ProductionNotFoundException e) {
            ConsoleUI.printError(e.getMessage());
        } catch (IOException e) {
            ConsoleUI.printError("Failed to export call sheet: " + e.getMessage());
        }
    }
}
