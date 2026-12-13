package com.stagecraft.ui.dashboard;

import com.stagecraft.model.Role;
import com.stagecraft.model.User;
import com.stagecraft.security.Permission;
import com.stagecraft.storage.DataContainer;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;

/**
 * Role-based dashboard for CASTING_MANAGER:
 * Audition candidate registration, role assignments, scoring & feedback,
 * shortlisting, accept/reject decisions, shortlisted rankings, and actor management.
 */
public class CastingManagerDashboard extends BaseDashboard {

    public CastingManagerDashboard(User currentUser, DataContainer container) {
        super(currentUser, container);
    }

    @Override
    public Role getSupportedRole() {
        return Role.CASTING_MANAGER;
    }

    @Override
    public void display() {
        boolean loggedIn = true;
        while (loggedIn) {
            printRoleHeader("CASTING MANAGER DASHBOARD");
            ConsoleUI.printMenuOption(1, "Actor Auditions, Scoring & Shortlisting Suite", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuOption(2, "Manage Cast & Actor Records", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuOption(3, "Import Actors from CSV");
            ConsoleUI.printMenuOption(4, "Test Access Control (Attempt Restricted Budget Access)", ConsoleUI.BRIGHT_MAGENTA);
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(5, "Save Data", ConsoleUI.BRIGHT_GREEN);
            ConsoleUI.printMenuOption(6, "Logout", ConsoleUI.BRIGHT_RED);
            ConsoleUI.printMenuFooter();

            int choice = InputUtil.readInt("Select an option (1-6): ", 1, 6);
            switch (choice) {
                case 1:
                    executeWithPermission(Permission.MANAGE_AUDITIONS, auditionMenu::display);
                    break;
                case 2:
                    executeWithPermission(Permission.MANAGE_CAST, castMenu::display);
                    break;
                case 3:
                    executeWithPermission(Permission.MANAGE_CAST, this::importActorsCsv);
                    InputUtil.pressEnterToContinue();
                    break;
                case 4:
                    executeWithPermission(Permission.MANAGE_BUDGET, budgetMenu::display);
                    InputUtil.pressEnterToContinue();
                    break;
                case 5:
                    handleSaveData();
                    InputUtil.pressEnterToContinue();
                    break;
                case 6:
                    handleLogout();
                    loggedIn = false;
                    break;
            }
        }
    }

    private void importActorsCsv() {
        ConsoleUI.printSectionTitle("Import Actors from CSV");
        String path = InputUtil.readOptionalString("Enter input CSV path", "sample_csv/sample_actors.csv");
        try {
            var res = csvService.importActorsFromCsv(path);
            ConsoleUI.printSuccess("Imported " + res.getImportedCount() + " actor(s), skipped "
                    + res.getSkippedCount() + " invalid row(s).");
        } catch (Exception e) {
            ConsoleUI.printError("CSV Import Error: " + e.getMessage());
        }
    }
}
