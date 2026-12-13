package com.stagecraft.ui;

import com.stagecraft.service.CsvService;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;
import java.io.IOException;

/**
 * Console submenu for exporting and importing StageCraft data in CSV format
 * with row-level validation and crash-free error reporting.
 */
public class CsvMenu {
    private final CsvService csvService;

    public CsvMenu(CsvService csvService) {
        this.csvService = csvService;
    }

    public void display() {
        boolean back = false;
        while (!back) {
            ConsoleUI.printMenuHeader("CSV IMPORT & EXPORT", "File Handling & Validated Collection Sync");
            ConsoleUI.printMenuOption(1, "Export Actor Records to CSV");
            ConsoleUI.printMenuOption(2, "Export Crew Records to CSV");
            ConsoleUI.printMenuOption(3, "Export Production Expenses to CSV");
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(4, "Import Actors from CSV (With Validation)", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuOption(5, "Import Equipment from CSV (With Validation)", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(6, "Return to Main Menu", ConsoleUI.BRIGHT_YELLOW);
            ConsoleUI.printMenuFooter();

            int choice = InputUtil.readInt("Select an option (1-6): ", 1, 6);
            switch (choice) {
                case 1:
                    exportActors();
                    InputUtil.pressEnterToContinue();
                    break;
                case 2:
                    exportCrew();
                    InputUtil.pressEnterToContinue();
                    break;
                case 3:
                    exportExpenses();
                    InputUtil.pressEnterToContinue();
                    break;
                case 4:
                    importActors();
                    InputUtil.pressEnterToContinue();
                    break;
                case 5:
                    importEquipment();
                    InputUtil.pressEnterToContinue();
                    break;
                case 6:
                    back = true;
                    break;
            }
        }
    }

    private void exportActors() {
        ConsoleUI.printSectionTitle("Export Actors to CSV");
        String path = InputUtil.readOptionalString("Enter output CSV path", "exports/actors.csv");
        try {
            int count = csvService.exportActorsToCsv(path);
            ConsoleUI.printSuccess("Exported " + count + " actor record(s) to " + path);
        } catch (IOException e) {
            ConsoleUI.printError("Export failed: " + e.getMessage());
        }
    }

    private void exportCrew() {
        ConsoleUI.printSectionTitle("Export Crew to CSV");
        String path = InputUtil.readOptionalString("Enter output CSV path", "exports/crew.csv");
        try {
            int count = csvService.exportCrewToCsv(path);
            ConsoleUI.printSuccess("Exported " + count + " crew record(s) to " + path);
        } catch (IOException e) {
            ConsoleUI.printError("Export failed: " + e.getMessage());
        }
    }

    private void exportExpenses() {
        ConsoleUI.printSectionTitle("Export Expenses to CSV");
        String path = InputUtil.readOptionalString("Enter output CSV path", "exports/expenses.csv");
        try {
            int count = csvService.exportExpensesToCsv(path);
            ConsoleUI.printSuccess("Exported " + count + " expense record(s) to " + path);
        } catch (IOException e) {
            ConsoleUI.printError("Export failed: " + e.getMessage());
        }
    }

    private void importActors() {
        ConsoleUI.printSectionTitle("Import Actors from CSV");
        ConsoleUI.printInfo("Expected columns: memberId,name,contactInfo,baseCompensation,characterName,assignedProductionId");
        String path = InputUtil.readOptionalString("Enter input CSV path", "sample_csv/sample_actors.csv");
        try {
            CsvService.ImportResult result = csvService.importActorsFromCsv(path);
            printImportReport("Actor Import", result);
        } catch (IOException e) {
            ConsoleUI.printError("Could not read CSV file: " + e.getMessage());
        }
    }

    private void importEquipment() {
        ConsoleUI.printSectionTitle("Import Equipment from CSV");
        ConsoleUI.printInfo("Expected columns: equipmentId,name,category,dailyRate[,condition]");
        String path = InputUtil.readOptionalString("Enter input CSV path", "sample_csv/sample_equipment.csv");
        try {
            CsvService.ImportResult result = csvService.importEquipmentFromCsv(path);
            printImportReport("Equipment Import", result);
        } catch (IOException e) {
            ConsoleUI.printError("Could not read CSV file: " + e.getMessage());
        }
    }

    private void printImportReport(String title, CsvService.ImportResult result) {
        ConsoleUI.printSuccess(title + " completed: " + result.getImportedCount()
                + " record(s) imported, " + result.getSkippedCount() + " invalid row(s) skipped.");
        if (!result.getErrors().isEmpty()) {
            ConsoleUI.printWarning("Validation warnings (handled safely without crashing):");
            for (String err : result.getErrors()) {
                System.out.println(ConsoleUI.YELLOW + "   - " + err + ConsoleUI.RESET);
            }
        }
    }
}
