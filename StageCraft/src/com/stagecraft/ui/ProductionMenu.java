package com.stagecraft.ui;

import com.stagecraft.exception.InvalidBudgetException;
import com.stagecraft.exception.ProductionNotFoundException;
import com.stagecraft.model.Production;
import com.stagecraft.model.ProductionStatus;
import com.stagecraft.service.ProductionService;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Console submenu for managing film production projects.
 */
public class ProductionMenu {
    private final ProductionService productionService;

    public ProductionMenu(ProductionService productionService) {
        this.productionService = productionService;
    }

    public void display() {
        boolean back = false;
        while (!back) {
            ConsoleUI.printMenuHeader("PRODUCTION MANAGEMENT", "Projects, Budgets & Timelines");
            ConsoleUI.printMenuOption(1, "Create New Production");
            ConsoleUI.printMenuOption(2, "View All Productions");
            ConsoleUI.printMenuOption(3, "View Productions Sorted by Budget");
            ConsoleUI.printMenuOption(4, "Search Production (ID / Title / Genre)");
            ConsoleUI.printMenuOption(5, "Update Production Details");
            ConsoleUI.printMenuOption(6, "Delete Production");
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(7, "Return to Main Menu", ConsoleUI.BRIGHT_YELLOW);
            ConsoleUI.printMenuFooter();

            int choice = InputUtil.readInt("Select an option (1-7): ", 1, 7);
            switch (choice) {
                case 1:
                    createProduction();
                    InputUtil.pressEnterToContinue();
                    break;
                case 2:
                    viewAllProductions();
                    InputUtil.pressEnterToContinue();
                    break;
                case 3:
                    viewSortedByBudget();
                    InputUtil.pressEnterToContinue();
                    break;
                case 4:
                    searchProduction();
                    InputUtil.pressEnterToContinue();
                    break;
                case 5:
                    updateProduction();
                    InputUtil.pressEnterToContinue();
                    break;
                case 6:
                    deleteProduction();
                    InputUtil.pressEnterToContinue();
                    break;
                case 7:
                    back = true;
                    break;
            }
        }
    }

    private void createProduction() {
        ConsoleUI.printSectionTitle("Create Production");
        String id = InputUtil.readString("Enter Production ID (e.g., PRD-102): ");
        String title = InputUtil.readString("Enter Movie Title: ");
        String genre = InputUtil.readString("Enter Genre (e.g., Sci-Fi, Drama): ");
        String description = InputUtil.readString("Enter Brief Description: ");
        double budget = InputUtil.readDouble("Enter Estimated Budget (Rs/INR): ", 0.0);
        LocalDate start = InputUtil.readLocalDate("Enter Production Start Date");
        LocalDate end = InputUtil.readLocalDate("Enter Production End Date");

        ConsoleUI.printInfo("Select Initial Status: 1. PLANNING | 2. PRE_PRODUCTION | 3. IN_PRODUCTION | 4. POST_PRODUCTION | 5. COMPLETED");
        int statusChoice = InputUtil.readInt("Choice (1-5): ", 1, 5);
        ProductionStatus status = ProductionStatus.values()[statusChoice - 1];

        try {
            productionService.createProduction(id, title, genre, description, budget, start, end, status);
            ConsoleUI.printSuccess("Production '" + title + "' registered successfully!");
        } catch (InvalidBudgetException | IllegalArgumentException e) {
            ConsoleUI.printError("Could not create production: " + e.getMessage());
        }
    }

    private void viewAllProductions() {
        ConsoleUI.printSectionTitle("All Production Projects");
        List<Production> list = productionService.getAllProductions();
        if (list.isEmpty()) {
            ConsoleUI.printWarning("No productions registered yet.");
            return;
        }
        printProductionTable(list);
    }

    private void viewSortedByBudget() {
        ConsoleUI.printSectionTitle("Productions Sorted by Budget");
        boolean ascending = InputUtil.readConfirmation("Sort in ascending order?");
        List<Production> list = productionService.getProductionsSortedByBudget(ascending);
        if (list.isEmpty()) {
            ConsoleUI.printWarning("No productions found.");
            return;
        }
        String[] headers = {"ID", "Title", "Genre", "Estimated Budget", "Status"};
        List<String[]> rows = new ArrayList<>();
        for (Production p : list) {
            rows.add(new String[]{
                    p.getProductionId(),
                    ConsoleUI.truncate(p.getTitle(), 28),
                    p.getGenre(),
                    ConsoleUI.formatMoney(p.getEstimatedBudget()),
                    p.getStatus().name()
            });
        }
        ConsoleUI.printTable(headers, rows);
    }

    private void searchProduction() {
        ConsoleUI.printSectionTitle("Search Production");
        String query = InputUtil.readString("Enter search keyword (ID, title or genre): ");
        List<Production> results = productionService.searchProductions(query);
        if (results.isEmpty()) {
            ConsoleUI.printWarning("No matching productions found.");
            return;
        }
        ConsoleUI.printInfo(String.format("Found %d matching production(s):", results.size()));
        printProductionTable(results);
    }

    private void updateProduction() {
        ConsoleUI.printSectionTitle("Update Production Details");
        String id = InputUtil.readString("Enter Production ID to update: ");
        try {
            Production p = productionService.getProductionById(id);
            ConsoleUI.printInfo("Current Record: " + p.getTitle() + " [" + p.getStatus() + "]");

            String title = InputUtil.readOptionalString("New Title", p.getTitle());
            String genre = InputUtil.readOptionalString("New Genre", p.getGenre());
            String desc = InputUtil.readOptionalString("New Description", p.getDescription());
            double budget = InputUtil.readDouble("New Budget (Rs/INR): ", 0.0);

            ConsoleUI.printInfo("Current Status: " + p.getStatus());
            ConsoleUI.printInfo("1. PLANNING | 2. PRE_PRODUCTION | 3. IN_PRODUCTION | 4. POST_PRODUCTION | 5. COMPLETED");
            int sc = InputUtil.readInt("Select Status (1-5): ", 1, 5);
            ProductionStatus status = ProductionStatus.values()[sc - 1];

            productionService.updateProduction(id, title, genre, desc, budget, status);
            ConsoleUI.printSuccess("Production updated successfully!");
        } catch (ProductionNotFoundException | InvalidBudgetException e) {
            ConsoleUI.printError("Update failed: " + e.getMessage());
        }
    }

    private void deleteProduction() {
        ConsoleUI.printSectionTitle("Delete Production");
        String id = InputUtil.readString("Enter Production ID to delete: ");
        if (InputUtil.readConfirmation("Are you sure you want to delete this production?")) {
            try {
                productionService.deleteProduction(id);
                ConsoleUI.printSuccess("Production deleted.");
            } catch (ProductionNotFoundException e) {
                ConsoleUI.printError(e.getMessage());
            }
        } else {
            ConsoleUI.printInfo("Deletion cancelled.");
        }
    }

    private void printProductionTable(List<Production> list) {
        String[] headers = {"ID", "Title", "Genre", "Budget", "Status", "Timeline"};
        List<String[]> rows = new ArrayList<>();
        for (Production p : list) {
            rows.add(new String[]{
                    p.getProductionId(),
                    ConsoleUI.truncate(p.getTitle(), 28),
                    p.getGenre(),
                    ConsoleUI.formatMoney(p.getEstimatedBudget()),
                    p.getStatus().name(),
                    p.getStartDate() + " to " + p.getEndDate()
            });
        }
        ConsoleUI.printTable(headers, rows);
    }
}
