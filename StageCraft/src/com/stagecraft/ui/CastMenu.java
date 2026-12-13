package com.stagecraft.ui;

import com.stagecraft.model.Actor;
import com.stagecraft.service.CastService;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;
import java.util.ArrayList;
import java.util.List;

/**
 * Console submenu for managing actors, character castings, and assignments.
 */
public class CastMenu {
    private final CastService castService;

    public CastMenu(CastService castService) {
        this.castService = castService;
    }

    public void display() {
        boolean back = false;
        while (!back) {
            ConsoleUI.printMenuHeader("CAST MANAGEMENT", "Actors, Characters & Movie Assignments");
            ConsoleUI.printMenuOption(1, "Register New Actor");
            ConsoleUI.printMenuOption(2, "View All Registered Actors");
            ConsoleUI.printMenuOption(3, "View Cast Members of a Production");
            ConsoleUI.printMenuOption(4, "Assign Actor to Movie / Character");
            ConsoleUI.printMenuOption(5, "Remove Actor from Production");
            ConsoleUI.printMenuOption(6, "Delete Actor Record");
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(7, "Return to Main Menu", ConsoleUI.BRIGHT_YELLOW);
            ConsoleUI.printMenuFooter();

            int choice = InputUtil.readInt("Select an option (1-7): ", 1, 7);
            switch (choice) {
                case 1:
                    registerActor();
                    InputUtil.pressEnterToContinue();
                    break;
                case 2:
                    viewAllActors();
                    InputUtil.pressEnterToContinue();
                    break;
                case 3:
                    viewCastByProduction();
                    InputUtil.pressEnterToContinue();
                    break;
                case 4:
                    assignActor();
                    InputUtil.pressEnterToContinue();
                    break;
                case 5:
                    removeActor();
                    InputUtil.pressEnterToContinue();
                    break;
                case 6:
                    deleteActor();
                    InputUtil.pressEnterToContinue();
                    break;
                case 7:
                    back = true;
                    break;
            }
        }
    }

    private void registerActor() {
        ConsoleUI.printSectionTitle("Register Actor");
        String id = InputUtil.readString("Enter Actor ID (e.g., ACT-05): ");
        String name = InputUtil.readString("Enter Actor Name: ");
        String contact = InputUtil.readString("Enter Contact Email / Phone: ");
        double comp = InputUtil.readDouble("Enter Base Compensation (Rs/INR): ", 0.0);
        String character = InputUtil.readString("Enter Character / Role Name: ");
        String movie = InputUtil.readString("Enter Assigned Production ID (or 'NONE'): ");
        if ("NONE".equalsIgnoreCase(movie)) movie = null;

        try {
            castService.registerActor(id, name, contact, comp, character, movie);
            ConsoleUI.printSuccess("Actor registered successfully!");
        } catch (IllegalArgumentException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void viewAllActors() {
        ConsoleUI.printSectionTitle("All Registered Actors");
        List<Actor> list = castService.getAllActors();
        if (list.isEmpty()) {
            ConsoleUI.printWarning("No actors registered.");
            return;
        }
        printActorsTable(list);
    }

    private void viewCastByProduction() {
        ConsoleUI.printSectionTitle("View Cast of Production");
        String prodId = InputUtil.readString("Enter Production ID (e.g., PRD-101): ");
        List<Actor> cast = castService.getActorsByProduction(prodId);
        if (cast.isEmpty()) {
            ConsoleUI.printWarning("No actors assigned to production '" + prodId + "'.");
            return;
        }
        ConsoleUI.printInfo("Cast list for Production [" + prodId + "]:");
        printActorsTable(cast);
    }

    private void assignActor() {
        ConsoleUI.printSectionTitle("Assign Actor to Movie");
        String actorId = InputUtil.readString("Enter Actor ID: ");
        String prodId = InputUtil.readString("Enter Production ID to assign to: ");
        String character = InputUtil.readString("Enter Character Name: ");

        if (castService.assignActorToProduction(actorId, prodId, character)) {
            ConsoleUI.printSuccess("Actor assigned successfully!");
        } else {
            ConsoleUI.printError("Actor ID not found.");
        }
    }

    private void removeActor() {
        ConsoleUI.printSectionTitle("Remove Actor from Production");
        String actorId = InputUtil.readString("Enter Actor ID: ");
        if (castService.removeActorFromProduction(actorId)) {
            ConsoleUI.printSuccess("Actor removed from production assignment.");
        } else {
            ConsoleUI.printError("Actor ID not found.");
        }
    }

    private void deleteActor() {
        ConsoleUI.printSectionTitle("Delete Actor");
        String actorId = InputUtil.readString("Enter Actor ID to delete: ");
        if (InputUtil.readConfirmation("Delete actor record permanently?")) {
            if (castService.deleteActor(actorId)) {
                ConsoleUI.printSuccess("Actor deleted.");
            } else {
                ConsoleUI.printError("Actor ID not found.");
            }
        }
    }

    private void printActorsTable(List<Actor> list) {
        String[] headers = {"ID", "Name", "Character / Role", "Production", "Compensation", "Contact"};
        List<String[]> rows = new ArrayList<>();
        for (Actor a : list) {
            rows.add(new String[]{
                    a.getMemberId(),
                    ConsoleUI.truncate(a.getName(), 22),
                    ConsoleUI.truncate(a.getCharacterName(), 22),
                    a.getAssignedProductionId() != null ? a.getAssignedProductionId() : "None",
                    ConsoleUI.formatMoney(a.getPaymentAmount()),
                    ConsoleUI.truncate(a.getContactInfo(), 26)
            });
        }
        ConsoleUI.printTable(headers, rows);
    }
}
