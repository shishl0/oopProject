package oopProject.ui.states;

import oopProject.exceptions.AcademicException;
import oopProject.models.academic.Course;
import oopProject.models.users.Dean;
import oopProject.models.users.User;

import java.util.List;


class DeanMenuState implements MenuState {

    private static final String GREEN = "\u001B[32m";
    private static final String RESET = "\u001B[0m";

    @Override
    public void handle(ConsoleContext ctx) {
        ctx.getCurrentUser().printMenu();
        int choice = ctx.readChoice("Your choice: ");

        switch (choice) {
            case 1 -> createCourse(ctx);
            case 2 -> assignTeacher(ctx);
            case 3 -> listCourses(ctx);
            case 4 -> facultyReport(ctx);
            case 5 -> ctx.setState(new UserManagementState(this));
            case 6 -> changePassword(ctx);
            case 7 -> editCourse(ctx);
            case 9 -> ctx.getCurrentUser().viewProfile();
            case 0 -> logout(ctx);
            default -> ctx.showError("Invalid option.");
        }
    }

    private void createCourse(ConsoleContext ctx) {
        String code = ctx.readLine("Course code: ").toUpperCase();
        String name = ctx.readLine("Course name: ");
        int credits = 0;
        while (credits < 1 || credits > 6) {
            String raw = ctx.readLine("Credits [1-6]: ");
            try { credits = Integer.parseInt(raw.trim()); }
            catch (NumberFormatException e) { ctx.showError("Enter 1-6."); }
        }
        String sem = ctx.readLine("Semester: ");
        try {
            ctx.getFacade().managerCreateCourse(ctx.getCurrentUser().getId(), code, name, credits, sem);
            ctx.showSuccess("Course " + code + " created.");
        } catch (AcademicException e) { ctx.showError(e.getMessage()); }
    }

    private void assignTeacher(ConsoleContext ctx) {
        String tid = ctx.readLine("Teacher ID  : ");
        String code = ctx.readLine("Course code : ").toUpperCase();
        try {
            ctx.getFacade().managerAssignTeacher(ctx.getCurrentUser().getId(), tid, code);
            ctx.showSuccess("Assigned.");
        } catch (AcademicException e) { ctx.showError(e.getMessage()); }
    }

    private void listCourses(ConsoleContext ctx) {
        List<Course> courses = ctx.getFacade().listCourses();
        System.out.println("\n  ── Courses ─────────────────────────────────────");
        courses.forEach(c -> System.out.printf("  %-8s │ %-30s │ %d cr%n",
            c.getCourseCode(), c.getName(), c.getCredits()));
        System.out.println();
    }

    private void facultyReport(ConsoleContext ctx) {
        User user = ctx.getCurrentUser();
        if (user instanceof Dean dean) {
            try {
                ctx.getFacade().printDeanReport(dean);
            } catch (AcademicException e) {
                ctx.showError(e.getMessage());
            }
        }
    }

    // Removed listUsers as it is now in UserManagementState
    
    private void editCourse(ConsoleContext ctx) {
        System.out.println("\n  ── Edit Course ─────────────────────────────────");
        String code = ctx.readLine("Target Course Code : ").toUpperCase();
        String newName = ctx.readLine("New Name (leave empty to keep)        : ");
        String newDesc = ctx.readLine("New Description (leave empty to keep) : ");
        
        int newCredits = 0;
        String rawCreds = ctx.readLine("New Credits [1-6] (leave empty to keep): ");
        if (!rawCreds.isBlank()) {
            try { newCredits = Integer.parseInt(rawCreds); }
            catch (NumberFormatException e) { ctx.showError("Credits must be a number."); return; }
        }
        
        String newSem = ctx.readLine("New Semester (leave empty to keep)    : ");
        
        try {
            ctx.getFacade().managerEditCourse(ctx.getCurrentUser().getId(), code, newName, newDesc, newCredits, newSem);
            ctx.showSuccess("Course " + code + " updated successfully.");
        } catch (AcademicException e) {
            ctx.showError(e.getMessage());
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
