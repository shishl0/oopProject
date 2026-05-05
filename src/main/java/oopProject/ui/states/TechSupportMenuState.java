package oopProject.ui.states;

import oopProject.exceptions.AcademicException;
import oopProject.models.complaint.Complaint;
import oopProject.models.users.TechSupportSpecialist;
import oopProject.models.users.User;

import java.util.List;

/**
 * State Pattern — TechSupport specialist's main interaction menu. Package-private.
 */
class TechSupportMenuState implements MenuState {

    private static final String GREEN = "\u001B[32m";
    private static final String RESET = "\u001B[0m";

    @Override
    public void handle(ConsoleContext ctx) {
        ctx.getCurrentUser().printMenu();
        int choice = ctx.readChoice("Your choice: ");

        switch (choice) {
            case 1 -> submitComplaint(ctx);
            case 2 -> viewOpenComplaints(ctx);
            case 3 -> resolveComplaint(ctx);
            case 4 -> rejectComplaint(ctx);
            case 5 -> viewSupportLog(ctx);
            case 6 -> changePassword(ctx);
            case 9 -> ctx.getCurrentUser().viewProfile();
            case 0 -> logout(ctx);
            default -> ctx.showError("Invalid option.");
        }
    }

    private void submitComplaint(ConsoleContext ctx) {
        System.out.println("\n  ── Submit a Complaint ──────────────────────────");
        String description = ctx.readLine("Describe the issue: ");
        try {
            String id = ctx.getFacade().submitComplaint(ctx.getCurrentUser().getId(), description);
            ctx.showSuccess("Complaint submitted. ID: " + id);
        } catch (AcademicException e) {
            ctx.showError(e.getMessage());
        }
    }

    private void viewOpenComplaints(ConsoleContext ctx) {
        List<Complaint> open = ctx.getFacade().getOpenComplaints();
        System.out.println("\n  ── Open Complaints ─────────────────────────────");
        if (open.isEmpty()) {
            System.out.println("  (No open complaints)");
        } else {
            open.forEach(c -> System.out.println("  " + c));
        }
        System.out.println("  ────────────────────────────────────────────────\n");
    }

    private void resolveComplaint(ConsoleContext ctx) {
        String cmpId      = ctx.readLine("Complaint ID     : ");
        String resolution = ctx.readLine("Resolution note  : ");
        try {
            ctx.getFacade().resolveComplaint(ctx.getCurrentUser().getId(), cmpId, resolution);
            ctx.showSuccess("Complaint " + cmpId + " resolved.");

            // Log the support action locally on the TechSupport object
            User user = ctx.getCurrentUser();
            if (user instanceof TechSupportSpecialist ts) {
                ts.logSupportAction("Resolved complaint " + cmpId);
                ctx.getFacade().saveUser(ts);
            }
        } catch (AcademicException e) {
            ctx.showError(e.getMessage());
        }
    }

    private void rejectComplaint(ConsoleContext ctx) {
        String cmpId  = ctx.readLine("Complaint ID : ");
        String reason = ctx.readLine("Reason       : ");
        try {
            ctx.getFacade().rejectComplaint(ctx.getCurrentUser().getId(), cmpId, reason);
            ctx.showSuccess("Complaint " + cmpId + " rejected.");
        } catch (AcademicException e) {
            ctx.showError(e.getMessage());
        }
    }

    private void viewSupportLog(ConsoleContext ctx) {
        User user = ctx.getCurrentUser();
        if (user instanceof TechSupportSpecialist ts) {
            System.out.println("\n  ── My Support Log ──────────────────────────────");
            var log = ts.getSupportLog();
            if (log.isEmpty()) {
                System.out.println("  (No actions this session)");
            } else {
                log.forEach(e -> System.out.println("  " + e));
            }
            System.out.println("  ────────────────────────────────────────────────\n");
        }
    }

    private void changePassword(ConsoleContext ctx) {
        String old = ctx.readLine("Current password: ");
        String nw  = ctx.readLine("New password    : ");
        try {
            ctx.getCurrentUser().changePassword(old, nw);
            ctx.getFacade().saveUser(ctx.getCurrentUser());
            ctx.showSuccess("Password changed.");
        } catch (Exception e) { ctx.showError(e.getMessage()); }
    }

    private void logout(ConsoleContext ctx) {
        System.out.println(GREEN + "\n  Logged out. See you next time! 👋" + RESET);
        ctx.clearCurrentUser();
        ctx.setState(new AuthMenuState());
    }
}
