package com.stagecraft.ui;

import com.stagecraft.model.AuditionCandidate;
import com.stagecraft.model.AuditionStatus;
import com.stagecraft.service.AuditionService;
import com.stagecraft.service.CastService;
import com.stagecraft.util.ConsoleUI;
import com.stagecraft.util.InputUtil;
import java.util.ArrayList;
import java.util.List;

/**
 * Console submenu for managing actor auditions, scoring, feedback, shortlisting,
 * accept/reject decisions, and promoting accepted candidates to the cast.
 */
public class AuditionMenu {
    private final AuditionService auditionService;
    private final CastService castService;

    public AuditionMenu(AuditionService auditionService, CastService castService) {
        this.auditionService = auditionService;
        this.castService = castService;
    }

    public void display() {
        boolean back = false;
        while (!back) {
            ConsoleUI.printMenuHeader("AUDITION & CASTING", "Candidates, Scores, Shortlisting & Decisions");
            ConsoleUI.printMenuOption(1, "Register Audition Candidate");
            ConsoleUI.printMenuOption(2, "Record Audition Score & Feedback");
            ConsoleUI.printMenuOption(3, "Shortlist Candidate");
            ConsoleUI.printMenuOption(4, "Accept or Reject Candidate");
            ConsoleUI.printMenuOption(5, "Display Shortlisted Actors (Ranked by Score)", ConsoleUI.BRIGHT_CYAN);
            ConsoleUI.printMenuOption(6, "View All Audition Candidates");
            ConsoleUI.printMenuOption(7, "Promote Accepted Candidate to Cast", ConsoleUI.BRIGHT_GREEN);
            ConsoleUI.printMenuOption(8, "Delete Audition Record");
            ConsoleUI.printMenuDivider();
            ConsoleUI.printMenuOption(9, "Return to Main Menu", ConsoleUI.BRIGHT_YELLOW);
            ConsoleUI.printMenuFooter();

            int choice = InputUtil.readInt("Select an option (1-9): ", 1, 9);
            switch (choice) {
                case 1:
                    registerCandidate();
                    InputUtil.pressEnterToContinue();
                    break;
                case 2:
                    recordScoreAndFeedback();
                    InputUtil.pressEnterToContinue();
                    break;
                case 3:
                    shortlistCandidate();
                    InputUtil.pressEnterToContinue();
                    break;
                case 4:
                    acceptOrRejectCandidate();
                    InputUtil.pressEnterToContinue();
                    break;
                case 5:
                    viewShortlistedRanked();
                    InputUtil.pressEnterToContinue();
                    break;
                case 6:
                    viewAllCandidates();
                    InputUtil.pressEnterToContinue();
                    break;
                case 7:
                    promoteCandidate();
                    InputUtil.pressEnterToContinue();
                    break;
                case 8:
                    deleteCandidate();
                    InputUtil.pressEnterToContinue();
                    break;
                case 9:
                    back = true;
                    break;
            }
        }
    }

    private void registerCandidate() {
        ConsoleUI.printSectionTitle("Register Audition Candidate");
        String audId = InputUtil.readString("Enter Audition ID (e.g., AUD-04): ");
        String name = InputUtil.readString("Enter Candidate Name: ");
        String contact = InputUtil.readString("Enter Contact Email / Phone: ");
        String prodId = InputUtil.readString("Enter Production ID (e.g., PRD-101): ");
        String role = InputUtil.readString("Enter Character / Role Name: ");

        try {
            auditionService.registerCandidate(audId, name, contact, prodId, role);
            ConsoleUI.printSuccess("Audition candidate '" + name + "' registered for role '" + role + "'!");
        } catch (IllegalArgumentException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void recordScoreAndFeedback() {
        ConsoleUI.printSectionTitle("Record Audition Score & Feedback");
        String audId = InputUtil.readString("Enter Audition ID: ");
        AuditionCandidate c = auditionService.getCandidateById(audId);
        if (c == null) {
            ConsoleUI.printError("Audition ID '" + audId + "' not found.");
            return;
        }
        double score = InputUtil.readDouble("Enter Audition Score (0.0 to 10.0): ", 0.0);
        if (score > 10.0) {
            ConsoleUI.printError("Score cannot exceed 10.0.");
            return;
        }
        String feedback = InputUtil.readString("Enter Casting Director Feedback: ");

        try {
            auditionService.recordScoreAndFeedback(audId, score, feedback);
            ConsoleUI.printSuccess("Score (" + score + "/10) and feedback recorded for " + c.getCandidateName() + ".");
        } catch (IllegalArgumentException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void shortlistCandidate() {
        ConsoleUI.printSectionTitle("Shortlist Candidate");
        String audId = InputUtil.readString("Enter Audition ID to shortlist: ");
        if (auditionService.updateStatus(audId, AuditionStatus.SHORTLISTED)) {
            ConsoleUI.printSuccess("Candidate [" + audId + "] moved to SHORTLISTED.");
        } else {
            ConsoleUI.printError("Audition ID not found.");
        }
    }

    private void acceptOrRejectCandidate() {
        ConsoleUI.printSectionTitle("Accept or Reject Candidate");
        String audId = InputUtil.readString("Enter Audition ID: ");
        AuditionCandidate c = auditionService.getCandidateById(audId);
        if (c == null) {
            ConsoleUI.printError("Audition ID '" + audId + "' not found.");
            return;
        }
        ConsoleUI.printInfo("Candidate: " + c.getCandidateName() + " | Role: " + c.getCharacterRole()
                + " | Score: " + c.getAuditionScore() + "/10");
        ConsoleUI.printInfo("1. ACCEPT | 2. REJECT");
        int decision = InputUtil.readInt("Select Decision (1-2): ", 1, 2);
        AuditionStatus newStatus = (decision == 1) ? AuditionStatus.ACCEPTED : AuditionStatus.REJECTED;

        auditionService.updateStatus(audId, newStatus);
        ConsoleUI.printSuccess("Candidate [" + audId + "] marked as " + newStatus + ".");
    }

    private void viewShortlistedRanked() {
        ConsoleUI.printSectionTitle("Shortlisted & Accepted Actors (Ranked by Score)");
        String prodId = InputUtil.readOptionalString("Filter by Production ID (leave blank for all)", "");
        List<AuditionCandidate> list = auditionService.getShortlistedRanked(prodId);
        if (list.isEmpty()) {
            ConsoleUI.printWarning("No shortlisted or accepted candidates found.");
            return;
        }
        printAuditionsTable(list);
    }

    private void viewAllCandidates() {
        ConsoleUI.printSectionTitle("All Audition Candidates");
        List<AuditionCandidate> list = auditionService.getAllCandidates();
        if (list.isEmpty()) {
            ConsoleUI.printWarning("No audition candidates registered.");
            return;
        }
        printAuditionsTable(list);
    }

    private void promoteCandidate() {
        ConsoleUI.printSectionTitle("Promote Accepted Candidate to Cast");
        String audId = InputUtil.readString("Enter Accepted Audition ID: ");
        String actorId = InputUtil.readString("Enter New Actor ID (e.g., ACT-05): ");
        double comp = InputUtil.readDouble("Enter Base Compensation (Rs/INR): ", 0.0);

        try {
            auditionService.promoteAcceptedCandidateToActor(audId, actorId, comp, castService);
            ConsoleUI.printSuccess("Candidate promoted to Cast as Actor [" + actorId + "]!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void deleteCandidate() {
        ConsoleUI.printSectionTitle("Delete Audition Record");
        String audId = InputUtil.readString("Enter Audition ID to delete: ");
        if (InputUtil.readConfirmation("Delete this audition record permanently?")) {
            if (auditionService.deleteCandidate(audId)) {
                ConsoleUI.printSuccess("Audition record deleted.");
            } else {
                ConsoleUI.printError("Audition ID not found.");
            }
        }
    }

    private void printAuditionsTable(List<AuditionCandidate> list) {
        String[] headers = {"ID", "Candidate", "Movie", "Role", "Score", "Status", "Feedback"};
        List<String[]> rows = new ArrayList<>();
        for (AuditionCandidate c : list) {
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
}
