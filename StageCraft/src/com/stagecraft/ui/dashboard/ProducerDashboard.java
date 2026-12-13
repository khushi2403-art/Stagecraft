package com.stagecraft.ui.dashboard;

import com.stagecraft.exception.ProductionNotFoundException;
import com.stagecraft.model.Production;
import com.stagecraft.model.Role;
import com.stagecraft.model.User;
import com.stagecraft.security.Permission;
import com.stagecraft.service.BudgetService;
import com.stagecraft.storage.DataContainer;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;
import java.util.List;

/**
 * Role-based dashboard for PRODUCER:
 * Production management, budgets, expenses, financial analytics & summaries,
 * call sheets, production progress, executive reports, and CSV exports.
 */
public class ProducerDashboard extends BaseDashboard {

    public ProducerDashboard(User currentUser, DataContainer container) {
        super(currentUser, container);
    }

    @Override
    public Role getSupportedRole() {
        return Role.PRODUCER;
    }

    @Override
    public void display() {
        boolean loggedIn = true;
        while (loggedIn) {
            printRoleHeader("PRODUCER DASHBOARD");
            ConsoleUI.printMenuOption(1, "Manage Productions (Create / Update / Search / Delete)");
            ConsoleUI.printMenuOption(2, "View Production Details");
            ConsoleUI.printMenuOption(3, "Budgets, Expenses & Financial Analytics", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuOption(4, "Generate Daily Call Sheets", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuOption(5, "View Overall Production Progress");
            ConsoleUI.printMenuOption(6, "View Executive Studio Reports", ConsoleUI.BRIGHT_MAGENTA);
            ConsoleUI.printMenuOption(7, "CSV Export & Import Tools");
            ConsoleUI.printMenuOption(8, "Run Multithreaded Production Simulation");
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(9, "Save Data", ConsoleUI.BRIGHT_GREEN);
            ConsoleUI.printMenuOption(10, "Logout", ConsoleUI.BRIGHT_RED);
            ConsoleUI.printMenuFooter();

            int choice = InputUtil.readInt("Select an option (1-10): ", 1, 10);
            switch (choice) {
                case 1:
                    executeWithPermission(Permission.MANAGE_PRODUCTIONS, productionMenu::display);
                    break;
                case 2:
                    executeWithPermission(Permission.VIEW_PRODUCTIONS, this::viewProductionDetails);
                    InputUtil.pressEnterToContinue();
                    break;
                case 3:
                    executeWithPermission(Permission.MANAGE_BUDGET, budgetMenu::display);
                    break;
                case 4:
                    executeWithPermission(Permission.GENERATE_CALL_SHEET, callSheetMenu::display);
                    break;
                case 5:
                    executeWithPermission(Permission.VIEW_PROGRESS, trackingMenu::display);
                    break;
                case 6:
                    executeWithPermission(Permission.VIEW_FINANCIAL_ANALYTICS, this::viewExecutiveReports);
                    InputUtil.pressEnterToContinue();
                    break;
                case 7:
                    executeWithPermission(Permission.CSV_IMPORT_EXPORT, csvMenu::display);
                    break;
                case 8:
                    executeWithPermission(Permission.RUN_SIMULATION, simulationMenu::display);
                    break;
                case 9:
                    handleSaveData();
                    InputUtil.pressEnterToContinue();
                    break;
                case 10:
                    handleLogout();
                    loggedIn = false;
                    break;
            }
        }
    }

    private void viewProductionDetails() {
        ConsoleUI.printSectionTitle("Production Details");
        List<Production> all = productionService.getAllProductions();
        if (all.isEmpty()) {
            ConsoleUI.printWarning("No productions available.");
            return;
        }
        printProductionsReadOnlyTable(all);
        String prodId = InputUtil.readOptionalString("Enter Production ID for detailed breakdown (or blank to skip)", "");
        if (!prodId.trim().isEmpty()) {
            try {
                Production p = productionService.getProductionById(prodId);
                double spent = budgetService.calculateTotalExpenditure(prodId);
                double remaining = budgetService.calculateRemainingBudget(prodId);
                double progress = trackingService.calculateCompletionPercentage(prodId);

                ConsoleUI.printSummaryBox("PRODUCTION EXECUTIVE OVERVIEW", new String[][]{
                        {"Production ID", p.getProductionId(), ConsoleUI.BRIGHT_YELLOW},
                        {"Title", p.getTitle(), ConsoleUI.BRIGHT_WHITE},
                        {"Genre", p.getGenre(), ConsoleUI.BRIGHT_CYAN},
                        {"Status", p.getStatus().name(), ConsoleUI.BRIGHT_GREEN},
                        {"Timeline", p.getStartDate() + " to " + p.getEndDate(), ConsoleUI.BRIGHT_WHITE},
                        {"Estimated Budget", ConsoleUI.formatMoney(p.getEstimatedBudget()), ConsoleUI.BRIGHT_CYAN},
                        {"Total Expenditure", ConsoleUI.formatMoney(spent), ConsoleUI.BRIGHT_YELLOW},
                        {"Remaining Budget", ConsoleUI.formatMoney(remaining), remaining >= 0 ? ConsoleUI.BRIGHT_GREEN : ConsoleUI.BRIGHT_RED},
                        {"Scene Completion", String.format("%.1f%%", progress), ConsoleUI.BRIGHT_MAGENTA},
                        {"Synopsis", ConsoleUI.truncate(p.getDescription(), 48), ConsoleUI.WHITE}
                });
            } catch (ProductionNotFoundException e) {
                ConsoleUI.printError(e.getMessage());
            }
        }
    }

    private void viewExecutiveReports() {
        ConsoleUI.printSectionTitle("Executive Studio Financial & Progress Reports");
        List<BudgetService.ProductionFinancialSummary> summaries = budgetService.getAllProductionFinancialSummaries();
        if (summaries.isEmpty()) {
            ConsoleUI.printWarning("No production data available for reporting.");
            return;
        }

        for (BudgetService.ProductionFinancialSummary s : summaries) {
            double progress = trackingService.calculateCompletionPercentage(s.getProductionId());
            ConsoleUI.printSummaryBox("REPORT: " + s.getTitle() + " (" + s.getProductionId() + ")", new String[][]{
                    {"Estimated Budget", ConsoleUI.formatMoney(s.getEstimatedBudget()), ConsoleUI.BRIGHT_CYAN},
                    {"Total Expenses", ConsoleUI.formatMoney(s.getTotalExpenses()), ConsoleUI.BRIGHT_YELLOW},
                    {"Remaining Balance", ConsoleUI.formatMoney(s.getRemainingBudget()), s.getRemainingBudget() >= 0 ? ConsoleUI.BRIGHT_GREEN : ConsoleUI.BRIGHT_RED},
                    {"Utilization %", String.format("%.2f%%", s.getUtilizationPercent()), s.isWarningTriggered() ? ConsoleUI.BRIGHT_RED : ConsoleUI.BRIGHT_GREEN},
                    {"Top Expense Category", s.getHighestCategory() + " (" + ConsoleUI.formatMoney(s.getHighestCategoryAmount()) + ")", ConsoleUI.BRIGHT_MAGENTA},
                    {"Filming Progress", String.format("%.1f%% Completed", progress), ConsoleUI.BRIGHT_CYAN}
            });
        }
    }
}
