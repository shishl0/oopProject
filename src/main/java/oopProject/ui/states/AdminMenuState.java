package oopProject.ui.states;

import oopProject.exceptions.AcademicException;
import oopProject.models.users.User;

/**
 * State Pattern — Admin's main interaction menu. Package-private.
 */
class AdminMenuState implements MenuState {

    private static final String GREEN = "\u001B[32m";
    private static final String RESET = "\u001B[0m";

    @Override
    public void handle(ConsoleContext ctx) {
        ctx.getCurrentUser().printMenu();
        int choice = ctx.readChoice("Your choice: ");

        switch (choice) {
            case 1 -> ctx.setState(new UserManagementState(this));
            case 4 -> viewAuditLog(ctx);
            case 5 -> publishAnnouncement(ctx);
            case 6 -> changePassword(ctx);
            case 9 -> ctx.getCurrentUser().viewProfile();
            case 0 -> logout(ctx);
            default -> ctx.showError("Invalid option.");
        }
    }

    // Removed listAllUsers, resetPassword, and toggleActivation as they are in UserManagementState

    private void viewAuditLog(ConsoleContext ctx) {
        User admin = ctx.getCurrentUser();
        if (admin instanceof oopProject.models.users.Admin a) {
            System.out.println("\n  ── Admin Audit Log ─────────────────────────────");
            var log = a.getAuditLog();
            if (log.isEmpty()) {
                System.out.println("  (No actions recorded this session)");
            } else {
                log.forEach(entry -> System.out.println("  " + entry));
            }
            System.out.println("  ────────────────────────────────────────────────\n");
        }
    }

    private void publishAnnouncement(ConsoleContext ctx) {
        String news = ctx.readLine("Announcement text: ");
        try {
            ctx.getFacade().adminPublishNews(ctx.getCurrentUser().getId(), news);
            ctx.showSuccess("Announcement published.");
        } catch (AcademicException e) {
            ctx.showError(e.getMessage());
        }
    }

    private void changePassword(ConsoleContext ctx) {
        String oldPw = ctx.readLine("Current password : ");
        String newPw = ctx.readLine("New password     : ");
        try {
            ctx.getCurrentUser().changePassword(oldPw, newPw);
            ctx.getFacade().saveUser(ctx.getCurrentUser());
            ctx.showSuccess("Password changed.");
        } catch (Exception e) {
            ctx.showError(e.getMessage());
        }
    }

    private void logout(ConsoleContext ctx) {
        System.out.println(GREEN + "\n  Logged out. See you next time! 👋" + RESET);
        ctx.clearCurrentUser();
        ctx.setState(new AuthMenuState());
    }
}
