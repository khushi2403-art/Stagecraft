package com.stagecraft.ui;

import com.stagecraft.exception.AuthenticationException;
import com.stagecraft.model.Role;
import com.stagecraft.model.User;
import com.stagecraft.service.AuthService;
import com.stagecraft.storage.DataContainer;
import com.stagecraft.storage.DataManager;
import com.stagecraft.ui.dashboard.DashboardFactory;
import com.stagecraft.ui.dashboard.RoleDashboard;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;
import java.util.ArrayList;
import java.util.List;

/**
 * Welcome screen and authentication gateway for StageCraft.
 * Handles Login, User Registration, Demo Account Reference, and Exit.
 */
public class LoginMenu {
    private final DataContainer container;
    private final AuthService authService;

    public LoginMenu(DataContainer container) {
        this.container = container;
        this.authService = new AuthService(container.getUsers());
    }

    public void start() {
        boolean running = true;
        while (running) {
            ConsoleUI.printMenuHeader("WELCOME TO STAGECRAFT", "Role-Based Film Production Access Portal");
            ConsoleUI.printMenuOption(1, "Login", ConsoleUI.BRIGHT_GREEN);
            ConsoleUI.printMenuOption(2, "Register New Account", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuOption(3, "View Pre-Seeded Role Accounts (Demo Guide)", ConsoleUI.BRIGHT_YELLOW);
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(4, "Exit", ConsoleUI.BRIGHT_RED);
            ConsoleUI.printMenuFooter();

            int choice = InputUtil.readInt("Select an option (1-4): ", 1, 4);
            switch (choice) {
                case 1:
                    handleLogin();
                    break;
                case 2:
                    handleRegister();
                    InputUtil.pressEnterToContinue();
                    break;
                case 3:
                    viewDemoAccounts();
                    InputUtil.pressEnterToContinue();
                    break;
                case 4:
                    if (InputUtil.readConfirmation("Save all changes before exiting?")) {
                        DataManager.saveData(container);
                    }
                    System.out.println("\n" + ConsoleUI.BRIGHT_GREEN
                            + "Thank you for using StageCraft Film & Production Manager. Goodbye!"
                            + ConsoleUI.RESET);
                    running = false;
                    break;
            }
        }
    }

    private void handleLogin() {
        ConsoleUI.printSectionTitle("User Login");
        String username = InputUtil.readString("Username: ");
        String password = InputUtil.readString("Password: ");

        try {
            User user = authService.login(username, password);
            ConsoleUI.printSuccess("Authentication successful! Welcome, " + user.getName() + ".");
            ConsoleUI.printSummaryBox("ACTIVE SESSION IDENTIFIED", new String[][]{
                    {"User ID", user.getUserId(), ConsoleUI.BRIGHT_YELLOW},
                    {"Name", user.getName(), ConsoleUI.BRIGHT_WHITE},
                    {"Assigned Role", user.getRole().getDisplayName(), ConsoleUI.BRIGHT_GREEN},
                    {"Linked Profile", user.getLinkedMemberId() != null ? user.getLinkedMemberId() : "Studio-Wide Access", ConsoleUI.BRIGHT_CYAN},
                    {"Permissions", user.getRole().getDescription(), ConsoleUI.WHITE}
            });

            RoleDashboard dashboard = DashboardFactory.createDashboard(user, container);
            dashboard.display();
        } catch (AuthenticationException e) {
            ConsoleUI.printError("[LOGIN FAILED] " + e.getMessage());
            InputUtil.pressEnterToContinue();
        }
    }

    private void handleRegister() {
        ConsoleUI.printSectionTitle("Register New StageCraft User");
        String name = InputUtil.readString("Enter Full Name: ");
        String username = InputUtil.readString("Choose Username (min 3 chars): ");
        String password = InputUtil.readString("Choose Password (min 4 chars): ");

        ConsoleUI.printInfo("Select Role:");
        Role[] roles = Role.values();
        for (int i = 0; i < roles.length; i++) {
            System.out.printf("   %s[%d]%s %-20s - %s%n",
                    ConsoleUI.BRIGHT_YELLOW, i + 1, ConsoleUI.RESET,
                    roles[i].getDisplayName(), roles[i].getDescription());
        }
        int roleIdx = InputUtil.readInt("Role Choice (1-" + roles.length + "): ", 1, roles.length);
        Role selectedRole = roles[roleIdx - 1];

        String linkedId = null;
        if (selectedRole == Role.ACTOR) {
            linkedId = InputUtil.readString("Enter Your Cast Actor ID (e.g., ACT-01): ");
        } else if (selectedRole == Role.CREW_MEMBER) {
            linkedId = InputUtil.readString("Enter Your Crew Member ID (e.g., CRW-02): ");
        } else if (selectedRole == Role.DIRECTOR) {
            linkedId = InputUtil.readOptionalString("Enter Your Director Crew ID (optional, e.g., CRW-01)", "");
        }

        try {
            User created = authService.registerUser(name, username, password, selectedRole, linkedId);
            DataManager.saveData(container);
            ConsoleUI.printSuccess("Account created! User ID: " + created.getUserId()
                    + " | Username: " + created.getUsername()
                    + " | Role: " + created.getRole().getDisplayName());
        } catch (AuthenticationException e) {
            ConsoleUI.printError("[REGISTRATION FAILED] " + e.getMessage());
        }
    }

    private void viewDemoAccounts() {
        ConsoleUI.printSectionTitle("Pre-Seeded Role Accounts (Password for all: pass123)");
        List<User> users = authService.getAllUsers();
        if (users.isEmpty()) {
            ConsoleUI.printWarning("No users registered.");
            return;
        }
        String[] headers = {"User ID", "Name", "Username", "Demo Password", "Role", "Linked ID"};
        List<String[]> rows = new ArrayList<>();
        for (User u : users) {
            rows.add(new String[]{
                    u.getUserId(),
                    ConsoleUI.truncate(u.getName(), 22),
                    u.getUsername(),
                    "pass123",
                    u.getRole().getDisplayName(),
                    u.getLinkedMemberId() != null ? u.getLinkedMemberId() : "All"
            });
        }
        ConsoleUI.printTable(headers, rows);
    }
}
