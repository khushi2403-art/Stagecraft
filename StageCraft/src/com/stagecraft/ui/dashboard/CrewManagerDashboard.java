package com.stagecraft.ui.dashboard;

import com.stagecraft.model.Role;
import com.stagecraft.model.User;
import com.stagecraft.security.Permission;
import com.stagecraft.storage.DataContainer;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;

/**
 * Role-based dashboard for CREW_MANAGER:
 * View/add/update crew members, create & assign tasks, set priorities & deadlines,
 * update statuses, view pending/completed tasks, and identify overdue tasks.
 */
public class CrewManagerDashboard extends BaseDashboard {

    public CrewManagerDashboard(User currentUser, DataContainer container) {
        super(currentUser, container);
    }

    @Override
    public Role getSupportedRole() {
        return Role.CREW_MANAGER;
    }

    @Override
    public void display() {
        boolean loggedIn = true;
        while (loggedIn) {
            printRoleHeader("CREW MANAGER DASHBOARD");
            ConsoleUI.printMenuOption(1, "Manage Crew Members (View / Register / Update / Delete)", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuOption(2, "Crew Task & Assignment Management (Priorities / Deadlines / Overdue)", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuOption(3, "Test Access Control (Attempt Restricted Equipment Maintenance)", ConsoleUI.BRIGHT_MAGENTA);
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(4, "Save Data", ConsoleUI.BRIGHT_GREEN);
            ConsoleUI.printMenuOption(5, "Logout", ConsoleUI.BRIGHT_RED);
            ConsoleUI.printMenuFooter();

            int choice = InputUtil.readInt("Select an option (1-5): ", 1, 5);
            switch (choice) {
                case 1:
                    executeWithPermission(Permission.MANAGE_CREW, crewMenu::display);
                    break;
                case 2:
                    executeWithPermission(Permission.MANAGE_ALL_TASKS, crewTaskMenu::display);
                    break;
                case 3:
                    executeWithPermission(Permission.MANAGE_MAINTENANCE, equipmentMenu::display);
                    InputUtil.pressEnterToContinue();
                    break;
                case 4:
                    handleSaveData();
                    InputUtil.pressEnterToContinue();
                    break;
                case 5:
                    handleLogout();
                    loggedIn = false;
                    break;
            }
        }
    }
}
