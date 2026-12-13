package com.stagecraft.ui;

import com.stagecraft.model.*;
import com.stagecraft.service.CrewService;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;
import java.util.ArrayList;
import java.util.List;

/**
 * Console submenu for managing production crew personnel.
 * Highlights runtime polymorphism through overridden responsibility descriptions.
 */
public class CrewMenu {
    private final CrewService crewService;

    public CrewMenu(CrewService crewService) {
        this.crewService = crewService;
    }

    public void display() {
        boolean back = false;
        while (!back) {
            ConsoleUI.printMenuHeader("CREW MANAGEMENT", "Departments & Polymorphic Roles");
            ConsoleUI.printMenuOption(1, "Register Director");
            ConsoleUI.printMenuOption(2, "Register Cinematographer");
            ConsoleUI.printMenuOption(3, "Register Editor");
            ConsoleUI.printMenuOption(4, "Register Sound Engineer");
            ConsoleUI.printMenuOption(5, "Register Production Assistant");
            ConsoleUI.printMenuOption(6, "View All Crew Members");
            ConsoleUI.printMenuOption(7, "View Crew by Department");
            ConsoleUI.printMenuOption(8, "Inspect Responsibilities (Polymorphism)", ConsoleUI.BRIGHT_MAGENTA);
            ConsoleUI.printMenuOption(9, "Update Crew Member Details");
            ConsoleUI.printMenuOption(10, "Delete Crew Member");
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(11, "Return to Previous Menu", ConsoleUI.BRIGHT_YELLOW);
            ConsoleUI.printMenuFooter();

            int choice = InputUtil.readInt("Select an option (1-11): ", 1, 11);
            switch (choice) {
                case 1:
                    registerDirector();
                    InputUtil.pressEnterToContinue();
                    break;
                case 2:
                    registerCinematographer();
                    InputUtil.pressEnterToContinue();
                    break;
                case 3:
                    registerEditor();
                    InputUtil.pressEnterToContinue();
                    break;
                case 4:
                    registerSoundEngineer();
                    InputUtil.pressEnterToContinue();
                    break;
                case 5:
                    registerProductionAssistant();
                    InputUtil.pressEnterToContinue();
                    break;
                case 6:
                    viewAllCrew();
                    InputUtil.pressEnterToContinue();
                    break;
                case 7:
                    viewCrewByDepartment();
                    InputUtil.pressEnterToContinue();
                    break;
                case 8:
                    inspectResponsibilities();
                    InputUtil.pressEnterToContinue();
                    break;
                case 9:
                    updateCrew();
                    InputUtil.pressEnterToContinue();
                    break;
                case 10:
                    deleteCrew();
                    InputUtil.pressEnterToContinue();
                    break;
                case 11:
                    back = true;
                    break;
            }
        }
    }

    private void registerDirector() {
        ConsoleUI.printSectionTitle("Register Director");
        String id = InputUtil.readString("Enter Member ID (e.g., CRW-10): ");
        String name = InputUtil.readString("Enter Director Name: ");
        String contact = InputUtil.readString("Enter Contact Email / Phone: ");
        double pay = InputUtil.readDouble("Enter Base Compensation (Rs/INR): ", 0.0);
        int exp = InputUtil.readInt("Enter Years of Experience: ", 0, 80);
        String vision = InputUtil.readString("Enter Director's Artistic Vision: ");

        try {
            crewService.registerCrewMember(new Director(id, name, contact, pay, exp, vision));
            ConsoleUI.printSuccess("Director registered successfully!");
        } catch (IllegalArgumentException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void registerCinematographer() {
        ConsoleUI.printSectionTitle("Register Cinematographer");
        String id = InputUtil.readString("Enter Member ID (e.g., CRW-11): ");
        String name = InputUtil.readString("Enter Name: ");
        String contact = InputUtil.readString("Enter Contact: ");
        double pay = InputUtil.readDouble("Enter Base Compensation (Rs/INR): ", 0.0);
        int exp = InputUtil.readInt("Enter Years of Experience: ", 0, 80);
        String camera = InputUtil.readString("Enter Preferred Camera / Lens Rig: ");

        try {
            crewService.registerCrewMember(new Cinematographer(id, name, contact, pay, exp, camera));
            ConsoleUI.printSuccess("Cinematographer registered successfully!");
        } catch (IllegalArgumentException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void registerEditor() {
        ConsoleUI.printSectionTitle("Register Editor");
        String id = InputUtil.readString("Enter Member ID (e.g., CRW-12): ");
        String name = InputUtil.readString("Enter Name: ");
        String contact = InputUtil.readString("Enter Contact: ");
        double pay = InputUtil.readDouble("Enter Base Compensation (Rs/INR): ", 0.0);
        int exp = InputUtil.readInt("Enter Years of Experience: ", 0, 80);
        String sw = InputUtil.readString("Enter Editing Software (e.g., Avid, Premiere): ");

        try {
            crewService.registerCrewMember(new Editor(id, name, contact, pay, exp, sw));
            ConsoleUI.printSuccess("Editor registered successfully!");
        } catch (IllegalArgumentException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void registerSoundEngineer() {
        ConsoleUI.printSectionTitle("Register Sound Engineer");
        String id = InputUtil.readString("Enter Member ID (e.g., CRW-13): ");
        String name = InputUtil.readString("Enter Name: ");
        String contact = InputUtil.readString("Enter Contact: ");
        double pay = InputUtil.readDouble("Enter Base Compensation (Rs/INR): ", 0.0);
        int exp = InputUtil.readInt("Enter Years of Experience: ", 0, 80);
        String console = InputUtil.readString("Enter Audio System / Console: ");

        try {
            crewService.registerCrewMember(new SoundEngineer(id, name, contact, pay, exp, console));
            ConsoleUI.printSuccess("Sound Engineer registered successfully!");
        } catch (IllegalArgumentException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void registerProductionAssistant() {
        ConsoleUI.printSectionTitle("Register Production Assistant");
        String id = InputUtil.readString("Enter Member ID (e.g., CRW-14): ");
        String name = InputUtil.readString("Enter Name: ");
        String contact = InputUtil.readString("Enter Contact: ");
        double pay = InputUtil.readDouble("Enter Base Compensation (Rs/INR): ", 0.0);
        int exp = InputUtil.readInt("Enter Years of Experience: ", 0, 80);
        String area = InputUtil.readString("Enter Assigned Area (e.g., Stage A, Craft Service): ");

        try {
            crewService.registerCrewMember(new ProductionAssistant(id, name, contact, pay, exp, area));
            ConsoleUI.printSuccess("Production Assistant registered successfully!");
        } catch (IllegalArgumentException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void viewAllCrew() {
        ConsoleUI.printSectionTitle("All Production Crew");
        List<CrewMember> list = crewService.getAllCrewMembers();
        if (list.isEmpty()) {
            ConsoleUI.printWarning("No crew members registered.");
            return;
        }
        printCrewTable(list);
    }

    private void viewCrewByDepartment() {
        ConsoleUI.printSectionTitle("View Crew by Department");
        String dept = InputUtil
                .readString("Enter Department (Directing / Cinematography / Post-Production / Sound / Operations): ");
        List<CrewMember> list = crewService.getCrewMembersByDepartment(dept);
        if (list.isEmpty()) {
            ConsoleUI.printWarning("No crew members found in department '" + dept + "'.");
            return;
        }
        printCrewTable(list);
    }

    private void inspectResponsibilities() {
        ConsoleUI.printSectionTitle("Member Responsibilities (Polymorphism)");
        String id = InputUtil.readString("Enter Crew Member ID: ");
        CrewMember cm = crewService.getCrewMemberById(id);
        if (cm == null) {
            ConsoleUI.printError("Member not found.");
            return;
        }
        ConsoleUI.printSummaryBox("DYNAMIC METHOD DISPATCH", new String[][] {
                { "Member ID", cm.getMemberId(), ConsoleUI.BRIGHT_YELLOW },
                { "Name", cm.getName(), ConsoleUI.BRIGHT_WHITE },
                { "Runtime Class", cm.getClass().getSimpleName(), ConsoleUI.BRIGHT_MAGENTA },
                { "Department", cm.getDepartment(), ConsoleUI.BRIGHT_CYAN },
                { "Responsibilities", cm.getResponsibilities(), ConsoleUI.BRIGHT_GREEN }
        });
    }

    private void updateCrew() {
        ConsoleUI.printSectionTitle("Update Crew Member Details");
        String id = InputUtil.readString("Enter Crew Member ID (e.g., CRW-02): ");
        CrewMember cm = crewService.getCrewMemberById(id);
        if (cm == null) {
            ConsoleUI.printError("Crew Member ID '" + id + "' not found.");
            return;
        }
        String name = InputUtil.readOptionalString("New Name", cm.getName());
        String contact = InputUtil.readOptionalString("New Contact", cm.getContactInfo());
        String dept = InputUtil.readOptionalString("New Department", cm.getDepartment());
        double comp = InputUtil.readDouble("New Base Compensation (Rs/INR): ", 0.0);

        if (crewService.updateCrewMember(id, name, contact, comp, dept)) {
            ConsoleUI.printSuccess("Crew member [" + id + "] updated successfully!");
        }
    }

    private void deleteCrew() {
        ConsoleUI.printSectionTitle("Delete Crew Member");
        String id = InputUtil.readString("Enter Member ID to delete: ");
        if (InputUtil.readConfirmation("Delete member permanently?")) {
            if (crewService.deleteCrewMember(id)) {
                ConsoleUI.printSuccess("Crew member deleted.");
            } else {
                ConsoleUI.printError("Member not found.");
            }
        }
    }

    private void printCrewTable(List<CrewMember> list) {
        String[] headers = { "ID", "Name", "Role", "Department", "Exp", "Compensation" };
        List<String[]> rows = new ArrayList<>();
        for (CrewMember cm : list) {
            rows.add(new String[] {
                    cm.getMemberId(),
                    ConsoleUI.truncate(cm.getName(), 22),
                    cm.getClass().getSimpleName(),
                    cm.getDepartment(),
                    cm.getExperienceYears() + " yrs",
                    ConsoleUI.formatMoney(cm.getPaymentAmount())
            });
        }
        ConsoleUI.printTable(headers, rows);
    }
}
