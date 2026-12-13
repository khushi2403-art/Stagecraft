package com.stagecraft.ui;

import com.stagecraft.exception.InvalidBudgetException;
import com.stagecraft.exception.ProductionNotFoundException;
import com.stagecraft.model.Expense;
import com.stagecraft.model.Production;
import com.stagecraft.service.BudgetService;
import com.stagecraft.service.ProductionService;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Console submenu for tracking production expenses and running Stream-based financial analytics.
 */
public class BudgetMenu {
    private final BudgetService budgetService;
    private final ProductionService productionService;

    public BudgetMenu(BudgetService budgetService, ProductionService productionService) {
        this.budgetService = budgetService;
        this.productionService = productionService;
    }

    public void display() {
        boolean back = false;
        while (!back) {
            ConsoleUI.printMenuHeader("BUDGET & FINANCIAL ANALYTICS", "Expenses, Utilization %, 80% Alerts & Comparisons");
            ConsoleUI.printMenuOption(1, "Record New Production Expense");
            ConsoleUI.printMenuOption(2, "View All Recorded Expenses");
            ConsoleUI.printMenuOption(3, "View Expenses by Production");
            ConsoleUI.printMenuOption(4, "View Expenses Sorted by Amount (Comparator)");
            ConsoleUI.printMenuOption(5, "Production Financial Analytics & Summary", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuOption(6, "Compare Budgets Across All Productions", ConsoleUI.BRIGHT_MAGENTA);
            ConsoleUI.printMenuOption(7, "Expense Breakdown by Category (Streams)", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(8, "Return to Main Menu", ConsoleUI.BRIGHT_YELLOW);
            ConsoleUI.printMenuFooter();

            int choice = InputUtil.readInt("Select an option (1-8): ", 1, 8);
            switch (choice) {
                case 1:
                    recordExpense();
                    InputUtil.pressEnterToContinue();
                    break;
                case 2:
                    viewAllExpenses();
                    InputUtil.pressEnterToContinue();
                    break;
                case 3:
                    viewExpensesByProduction();
                    InputUtil.pressEnterToContinue();
                    break;
                case 4:
                    viewExpensesSorted();
                    InputUtil.pressEnterToContinue();
                    break;
                case 5:
                    viewBudgetSummary();
                    InputUtil.pressEnterToContinue();
                    break;
                case 6:
                    compareProductions();
                    InputUtil.pressEnterToContinue();
                    break;
                case 7:
                    viewCategoryBreakdown();
                    InputUtil.pressEnterToContinue();
                    break;
                case 8:
                    back = true;
                    break;
            }
        }
    }

    private void recordExpense() {
        ConsoleUI.printSectionTitle("Record Expense");
        String expId = InputUtil.readString("Enter Expense ID (e.g., EXP-06): ");
        String prodId = InputUtil.readString("Enter Production ID (e.g., PRD-101): ");
        String cat = InputUtil.readString("Enter Category (e.g., Catering, Wardrobe, Permits, VFX): ");
        String desc = InputUtil.readString("Enter Description: ");
        double amount = InputUtil.readDouble("Enter Amount (Rs/INR): ", 0.01);
        LocalDate date = InputUtil.readLocalDate("Enter Expense Date");

        try {
            budgetService.recordExpense(expId, prodId, cat, desc, amount, date);
            ConsoleUI.printSuccess("Expense logged successfully!");
            if (budgetService.isOverWarningThreshold(prodId)) {
                double pct = budgetService.calculateBudgetUtilizationPercent(prodId);
                ConsoleUI.printWarning(String.format(
                        "BUDGET ALERT: Production [%s] has utilized %.1f%% of its budget (crossed 80%% threshold)!",
                        prodId, pct));
            }
        } catch (InvalidBudgetException | ProductionNotFoundException | IllegalArgumentException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void viewAllExpenses() {
        ConsoleUI.printSectionTitle("All Recorded Expenses");
        List<Expense> list = budgetService.getAllExpenses();
        if (list.isEmpty()) {
            ConsoleUI.printWarning("No expenses recorded.");
            return;
        }
        printExpensesTable(list);
        ConsoleUI.printInfo("Total Global Expenditure: " + ConsoleUI.formatMoney(budgetService.calculateTotalExpenditure(null)));
    }

    private void viewExpensesByProduction() {
        ConsoleUI.printSectionTitle("View Expenses by Production");
        String prodId = InputUtil.readString("Enter Production ID: ");
        List<Expense> list = budgetService.getExpensesByProduction(prodId);
        if (list.isEmpty()) {
            ConsoleUI.printWarning("No expenses logged for production '" + prodId + "'.");
            return;
        }
        printExpensesTable(list);
        ConsoleUI.printInfo("Total Expenditure for " + prodId + ": "
                + ConsoleUI.formatMoney(budgetService.calculateTotalExpenditure(prodId)));
    }

    private void viewExpensesSorted() {
        ConsoleUI.printSectionTitle("Expenses Sorted by Amount");
        String prodId = InputUtil.readString("Enter Production ID: ");
        boolean ascending = InputUtil.readConfirmation("Sort in ascending order?");
        List<Expense> list = budgetService.getExpensesSortedByAmount(prodId, ascending);
        if (list.isEmpty()) {
            ConsoleUI.printWarning("No expenses found.");
            return;
        }
        printExpensesTable(list);
    }

    private void viewBudgetSummary() {
        ConsoleUI.printSectionTitle("Production Financial Analytics Summary");
        String prodId = InputUtil.readString("Enter Production ID (e.g., PRD-101 or PRD-102): ");
        try {
            Production prod = productionService.getProductionById(prodId);
            double estimated = prod.getEstimatedBudget();
            double totalSpent = budgetService.calculateTotalExpenditure(prodId);
            double remaining = budgetService.calculateRemainingBudget(prodId);
            double utilization = budgetService.calculateBudgetUtilizationPercent(prodId);
            boolean warning80 = budgetService.isOverWarningThreshold(prodId);
            Map.Entry<String, Double> highestCat = budgetService.getHighestExpenseCategory(prodId);

            String topCatDisplay = (highestCat != null)
                    ? highestCat.getKey() + " (" + ConsoleUI.formatMoney(highestCat.getValue()) + ")"
                    : "None recorded";

            String healthLabel;
            String healthColor;
            if (remaining < 0) {
                healthLabel = "OVER BUDGET - CRITICAL";
                healthColor = ConsoleUI.BRIGHT_RED;
            } else if (warning80) {
                healthLabel = "WARNING: CROSSED 80% BUDGET LIMIT";
                healthColor = ConsoleUI.BRIGHT_RED;
            } else {
                healthLabel = "HEALTHY (UNDER 80% THRESHOLD)";
                healthColor = ConsoleUI.BRIGHT_GREEN;
            }

            ConsoleUI.printSummaryBox("FINANCIAL ANALYTICS: " + prod.getProductionId(), new String[][]{
                    {"Production", prod.getTitle() + " (" + prod.getProductionId() + ")", ConsoleUI.BRIGHT_WHITE},
                    {"Total Estimated Budget", ConsoleUI.formatMoney(estimated), ConsoleUI.BRIGHT_CYAN},
                    {"Total Expenses", ConsoleUI.formatMoney(totalSpent), ConsoleUI.BRIGHT_YELLOW},
                    {"Remaining Budget", ConsoleUI.formatMoney(remaining), remaining >= 0 ? ConsoleUI.BRIGHT_GREEN : ConsoleUI.BRIGHT_RED},
                    {"Budget Utilization", String.format("%.2f%%", utilization), warning80 ? ConsoleUI.BRIGHT_RED : ConsoleUI.BRIGHT_GREEN},
                    {"Highest Expense Category", topCatDisplay, ConsoleUI.BRIGHT_MAGENTA},
                    {"Financial Health", healthLabel, healthColor}
            });

            if (warning80) {
                ConsoleUI.printWarning("ALERT: Expenses have crossed 80% of the estimated budget! Review cost controls immediately.");
            }
        } catch (ProductionNotFoundException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void compareProductions() {
        ConsoleUI.printSectionTitle("Cross-Production Financial Comparison");
        List<BudgetService.ProductionFinancialSummary> summaries = budgetService.getAllProductionFinancialSummaries();
        if (summaries.isEmpty()) {
            ConsoleUI.printWarning("No productions available to compare.");
            return;
        }

        String[] headers = {"ID", "Title", "Est. Budget", "Spent", "Remaining", "Util %", "Top Category", "Alert"};
        List<String[]> rows = new ArrayList<>();
        for (BudgetService.ProductionFinancialSummary s : summaries) {
            rows.add(new String[]{
                    s.getProductionId(),
                    ConsoleUI.truncate(s.getTitle(), 20),
                    ConsoleUI.formatMoney(s.getEstimatedBudget()),
                    ConsoleUI.formatMoney(s.getTotalExpenses()),
                    ConsoleUI.formatMoney(s.getRemainingBudget()),
                    String.format("%.1f%%", s.getUtilizationPercent()),
                    ConsoleUI.truncate(s.getHighestCategory(), 18),
                    s.isWarningTriggered() ? "WARNING (80%+)" : "OK"
            });
        }
        ConsoleUI.printTable(headers, rows);

        double totalStudioBudget = budgetService.calculateTotalEstimatedBudgetAllProductions();
        double totalStudioSpent = budgetService.calculateTotalExpenditure(null);
        double globalUtil = (totalStudioBudget > 0) ? (totalStudioSpent / totalStudioBudget) * 100.0 : 0.0;
        ConsoleUI.printInfo(String.format(
                "Studio Totals -> Estimated: %s | Spent: %s | Remaining: %s | Overall Utilization: %.2f%%",
                ConsoleUI.formatMoney(totalStudioBudget),
                ConsoleUI.formatMoney(totalStudioSpent),
                ConsoleUI.formatMoney(totalStudioBudget - totalStudioSpent),
                globalUtil));
    }

    private void viewCategoryBreakdown() {
        ConsoleUI.printSectionTitle("Expense Breakdown by Category (Streams)");
        String prodId = InputUtil.readOptionalString("Filter by Production ID (leave blank for all)", "");
        if (prodId.trim().isEmpty()) {
            prodId = null;
        }
        Map<String, Double> breakdown = budgetService.getExpensesByCategory(prodId);
        if (breakdown.isEmpty()) {
            ConsoleUI.printWarning("No expenses recorded for this selection.");
            return;
        }

        double total = budgetService.calculateTotalExpenditure(prodId);
        String[] headers = {"Category", "Total Spent", "Share %"};
        List<String[]> rows = new ArrayList<>();
        for (Map.Entry<String, Double> entry : breakdown.entrySet()) {
            double share = (total > 0) ? (entry.getValue() / total) * 100.0 : 0.0;
            rows.add(new String[]{
                    entry.getKey(),
                    ConsoleUI.formatMoney(entry.getValue()),
                    String.format("%.1f%%", share)
            });
        }
        ConsoleUI.printTable(headers, rows);

        Map.Entry<String, Double> highest = budgetService.getHighestExpenseCategory(prodId);
        if (highest != null) {
            ConsoleUI.printInfo("Highest Expense Category: " + highest.getKey()
                    + " (" + ConsoleUI.formatMoney(highest.getValue()) + ")");
        }
    }

    private void printExpensesTable(List<Expense> list) {
        String[] headers = {"ID", "Movie", "Category", "Amount", "Date", "Notes"};
        List<String[]> rows = new ArrayList<>();
        for (Expense e : list) {
            rows.add(new String[]{
                    e.getExpenseId(),
                    e.getProductionId(),
                    ConsoleUI.truncate(e.getCategory(), 24),
                    ConsoleUI.formatMoney(e.getAmount()),
                    e.getExpenseDate().toString(),
                    ConsoleUI.truncate(e.getDescription(), 34)
            });
        }
        ConsoleUI.printTable(headers, rows);
    }
}
