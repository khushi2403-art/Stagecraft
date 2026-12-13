package com.stagecraft.ui.dashboard;

import com.stagecraft.model.*;
import com.stagecraft.security.Permission;
import com.stagecraft.storage.DataContainer;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Role-based dashboard for DIRECTOR:
 * Assigned productions, shooting schedules & scene priorities, upcoming/delayed scenes,
 * read-only actor/casting & audition shortlists, call sheet generation, and crew tasks.
 */
public class DirectorDashboard extends BaseDashboard {

    public DirectorDashboard(User currentUser, DataContainer container) {
        super(currentUser, container);
    }

    @Override
    public Role getSupportedRole() {
        return Role.DIRECTOR;
    }

    @Override
    public void display() {
        boolean loggedIn = true;
        while (loggedIn) {
            printRoleHeader("DIRECTOR DASHBOARD");
            ConsoleUI.printMenuOption(1, "View Assigned Productions");
            ConsoleUI.printMenuOption(2, "Manage Shooting Schedule, Priorities & Delayed Scenes", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuOption(3, "View Actor & Casting Details (Read-Only)");
            ConsoleUI.printMenuOption(4, "View Audition Results & Shortlisted Actors (Read-Only)");
            ConsoleUI.printMenuOption(5, "Generate & View Daily Call Sheets", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuOption(6, "View Assigned Crew & Crew Tasks (Read-Only)");
            ConsoleUI.printMenuOption(7, "Test Access Control (Attempt Restricted Budget Edit)", ConsoleUI.BRIGHT_MAGENTA);
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(8, "Save Data", ConsoleUI.BRIGHT_GREEN);
            ConsoleUI.printMenuOption(9, "Logout", ConsoleUI.BRIGHT_RED);
            ConsoleUI.printMenuFooter();

            int choice = InputUtil.readInt("Select an option (1-9): ", 1, 9);
            switch (choice) {
                case 1:
                    executeWithPermission(Permission.VIEW_PRODUCTIONS, this::viewAssignedProductions);
                    InputUtil.pressEnterToContinue();
                    break;
                case 2:
                    executeWithPermission(Permission.MANAGE_SCHEDULE, scheduleMenu::display);
                    break;
                case 3:
                    executeWithPermission(Permission.VIEW_CAST, this::viewCastDetails);
                    InputUtil.pressEnterToContinue();
                    break;
                case 4:
                    executeWithPermission(Permission.VIEW_AUDITIONS, this::viewAuditionShortlist);
                    InputUtil.pressEnterToContinue();
                    break;
                case 5:
                    executeWithPermission(Permission.GENERATE_CALL_SHEET, callSheetMenu::display);
                    break;
                case 6:
                    executeWithPermission(Permission.VIEW_CREW, this::viewCrewAndTasks);
                    InputUtil.pressEnterToContinue();
                    break;
                case 7:
                    // Explicit RBAC verification: Director does NOT have MANAGE_BUDGET
                    executeWithPermission(Permission.MANAGE_BUDGET, budgetMenu::display);
                    InputUtil.pressEnterToContinue();
                    break;
                case 8:
                    handleSaveData();
                    InputUtil.pressEnterToContinue();
                    break;
                case 9:
                    handleLogout();
                    loggedIn = false;
                    break;
            }
        }
    }

    private void viewAssignedProductions() {
        ConsoleUI.printSectionTitle("Director Assigned Productions");
        String linkedDirectorId = currentUser.getLinkedMemberId();
        List<Production> all = productionService.getAllProductions();

        if (linkedDirectorId != null) {
            List<Production> assigned = all.stream()
                    .filter(p -> linkedDirectorId.equalsIgnoreCase(p.getDirectorId()))
                    .collect(Collectors.toList());
            if (!assigned.isEmpty()) {
                ConsoleUI.printInfo("Productions assigned to Director ID [" + linkedDirectorId + "]:");
                printProductionsReadOnlyTable(assigned);
                return;
            }
        }
        ConsoleUI.printInfo("Showing studio productions:");
        printProductionsReadOnlyTable(all);
    }

    private void viewCastDetails() {
        ConsoleUI.printSectionTitle("Cast & Character Roster (Director View)");
        String prodId = InputUtil.readOptionalString("Filter by Production ID (leave blank for all)", "");
        List<Actor> actors = prodId.trim().isEmpty()
                ? castService.getAllActors()
                : castService.getActorsByProduction(prodId);

        if (actors.isEmpty()) {
            ConsoleUI.printWarning("No actors found.");
            return;
        }
        String[] headers = {"Actor ID", "Name", "Character / Role", "Production", "Contact"};
        List<String[]> rows = new ArrayList<>();
        for (Actor a : actors) {
            rows.add(new String[]{
                    a.getMemberId(),
                    ConsoleUI.truncate(a.getName(), 22),
                    ConsoleUI.truncate(a.getCharacterName(), 22),
                    a.getAssignedProductionId() != null ? a.getAssignedProductionId() : "None",
                    ConsoleUI.truncate(a.getContactInfo(), 26)
            });
        }
        ConsoleUI.printTable(headers, rows);
    }

    private void viewAuditionShortlist() {
        ConsoleUI.printSectionTitle("Audition Results & Shortlisted Actors");
        String prodId = InputUtil.readOptionalString("Filter by Production ID (leave blank for all)", "");
        List<AuditionCandidate> shortlisted = auditionService.getShortlistedRanked(prodId);
        if (shortlisted.isEmpty()) {
            ConsoleUI.printWarning("No shortlisted actors found.");
            return;
        }
        String[] headers = {"Audition ID", "Candidate", "Movie", "Role", "Score", "Status", "Feedback"};
        List<String[]> rows = new ArrayList<>();
        for (AuditionCandidate c : shortlisted) {
            rows.add(new String[]{
                    c.getAuditionId(),
                    ConsoleUI.truncate(c.getCandidateName(), 20),
                    c.getProductionId() != null ? c.getProductionId() : "N/A",
                    ConsoleUI.truncate(c.getCharacterRole(), 18),
                    String.format("%.1f/10", c.getAuditionScore()),
                    c.getStatus().name(),
                    ConsoleUI.truncate(c.getFeedback(), 28)
            });
        }
        ConsoleUI.printTable(headers, rows);
    }

    private void viewCrewAndTasks() {
        ConsoleUI.printSectionTitle("Production Crew & Assigned Tasks");
        List<CrewMember> crew = crewService.getAllCrewMembers();
        if (crew.isEmpty()) {
            ConsoleUI.printWarning("No crew members registered.");
        } else {
            String[] cHeaders = {"ID", "Name", "Role", "Department", "Exp"};
            List<String[]> cRows = new ArrayList<>();
            for (CrewMember cm : crew) {
                cRows.add(new String[]{
                        cm.getMemberId(),
                        ConsoleUI.truncate(cm.getName(), 22),
                        cm.getClass().getSimpleName(),
                        cm.getDepartment(),
                        cm.getExperienceYears() + " yrs"
                });
            }
            ConsoleUI.printTable(cHeaders, cRows);
        }

        ConsoleUI.printSectionTitle("Active Crew Task Assignments");
        List<CrewTask> tasks = crewTaskService.getAllTasksSortedByPriority();
        if (tasks.isEmpty()) {
            ConsoleUI.printWarning("No crew tasks assigned.");
            return;
        }
        String[] tHeaders = {"Task ID", "Title", "Assigned Crew", "Priority", "Deadline", "Status"};
        List<String[]> tRows = new ArrayList<>();
        for (CrewTask t : tasks) {
            tRows.add(new String[]{
                    t.getTaskId(),
                    ConsoleUI.truncate(t.getTitle(), 24),
                    t.getAssignedCrewId(),
                    t.getPriority().name(),
                    t.getDeadline() != null ? t.getDeadline().toString() : "N/A",
                    t.getStatus().name()
            });
        }
        ConsoleUI.printTable(tHeaders, tRows);
    }
}
