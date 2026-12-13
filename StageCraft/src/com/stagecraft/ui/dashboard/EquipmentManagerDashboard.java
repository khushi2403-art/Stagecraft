package com.stagecraft.ui.dashboard;

import com.stagecraft.model.Role;
import com.stagecraft.model.User;
import com.stagecraft.security.Permission;
import com.stagecraft.storage.DataContainer;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;

/**
 * Role-based dashboard for EQUIPMENT_MANAGER:
 * Full equipment inventory, add/update gear, allocate/release (blocking damaged gear),
 * condition updates, maintenance logging, repair costs, maintenance history & due alerts.
 */
public class EquipmentManagerDashboard extends BaseDashboard {

    public EquipmentManagerDashboard(User currentUser, DataContainer container) {
        super(currentUser, container);
    }

    @Override
    public Role getSupportedRole() {
        return Role.EQUIPMENT_MANAGER;
    }

    @Override
    public void display() {
        boolean loggedIn = true;
        while (loggedIn) {
            printRoleHeader("EQUIPMENT MANAGER DASHBOARD");
            ConsoleUI.printMenuOption(1, "Equipment Inventory, Allocation & Maintenance Suite", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuOption(2, "Import Equipment from CSV");
            ConsoleUI.printMenuOption(3, "Test Access Control (Attempt Restricted Budget Access)", ConsoleUI.BRIGHT_MAGENTA);
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(4, "Save Data", ConsoleUI.BRIGHT_GREEN);
            ConsoleUI.printMenuOption(5, "Logout", ConsoleUI.BRIGHT_RED);
            ConsoleUI.printMenuFooter();

            int choice = InputUtil.readInt("Select an option (1-5): ", 1, 5);
            switch (choice) {
                case 1:
                    executeWithPermission(Permission.MANAGE_EQUIPMENT, equipmentMenu::display);
                    break;
                case 2:
                    executeWithPermission(Permission.MANAGE_EQUIPMENT, this::importEquipmentCsv);
                    InputUtil.pressEnterToContinue();
                    break;
                case 3:
                    executeWithPermission(Permission.MANAGE_BUDGET, budgetMenu::display);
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

    private void importEquipmentCsv() {
        ConsoleUI.printSectionTitle("Import Equipment from CSV");
        String path = InputUtil.readOptionalString("Enter input CSV path", "sample_csv/sample_equipment.csv");
        try {
            var res = csvService.importEquipmentFromCsv(path);
            ConsoleUI.printSuccess("Imported " + res.getImportedCount() + " equipment item(s), skipped "
                    + res.getSkippedCount() + " invalid row(s).");
        } catch (Exception e) {
            ConsoleUI.printError("CSV Import Error: " + e.getMessage());
        }
    }
}
