package oopProject.ui.states;

import oopProject.exceptions.AcademicException;
import oopProject.models.academic.Course;
import oopProject.models.users.User;

import java.util.List;


class ManagerMenuState implements MenuState {

    private static final String GREEN = "\u001B[32m";
    private static final String RESET = "\u001B[0m";

    @Override
    public void handle(ConsoleContext ctx) {
        User manager = ctx.getCurrentUser();
        manager.printMenu();
        int choice = ctx.readChoice("Your choice: ");

        switch (choice) {
            case 1 -> createCourse(ctx, manager);
            case 2 -> assignTeacher(ctx, manager);
            case 3 -> listCourses(ctx);
            case 4 -> ctx.setState(new UserManagementState(this));
            case 5 -> changePassword(ctx, manager);
            case 7 -> editCourse(ctx, manager);
            case 9 -> manager.viewProfile();
            case 0 -> logout(ctx);
            default -> ctx.showError("Invalid option.");
        }
    }

    private void editCourse(ConsoleContext ctx, User manager) {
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
            ctx.getFacade().managerEditCourse(manager.getId(), code, newName, newDesc, newCredits, newSem);
            ctx.showSuccess("Course " + code + " updated successfully.");
        } catch (AcademicException e) {
            ctx.showError(e.getMessage());
        }
    }

    private void createCourse(ConsoleContext ctx, User manager) {
        System.out.println("\n  ── Create New Course ───────────────────────────");
        String code   = ctx.readLine("Course code (e.g. CS301): ").toUpperCase();
        String name   = ctx.readLine("Course name             : ");
        int    credits = 0;
        while (credits < 1 || credits > 6) {
            String raw = ctx.readLine("Credits [1-6]           : ");
            try { credits = Integer.parseInt(raw); }
            catch (NumberFormatException e) { ctx.showError("Enter a number 1-6."); }
        }
        String semester = ctx.readLine("Semester (e.g. Fall-2026): ");
        try {
            ctx.getFacade().managerCreateCourse(manager.getId(), code, name, credits, semester);
            ctx.showSuccess("Course [" + code + "] created successfully.");
        } catch (AcademicException e) {
            ctx.showError(e.getMessage());
        }
    }

    private void assignTeacher(ConsoleContext ctx, User manager) {
        String teacherId  = ctx.readLine("Teacher ID   : ");
        String courseCode = ctx.readLine("Course code  : ").toUpperCase();
        try {
            ctx.getFacade().managerAssignTeacher(manager.getId(), teacherId, courseCode);
            ctx.showSuccess("Teacher " + teacherId + " assigned to " + courseCode);
        } catch (AcademicException e) {
            ctx.showError(e.getMessage());
        }
    }

    private void listCourses(ConsoleContext ctx) {
        List<Course> courses = ctx.getFacade().listCourses();
        System.out.println("\n  ── All Courses ─────────────────────────────────");
        if (courses.isEmpty()) {
            System.out.println("  (No courses found)");
        } else {
            courses.forEach(c -> System.out.printf(
                "  %-8s │ %-30s │ %d cr │ %s%n",
                c.getCourseCode(), c.getName(), c.getCredits(), c.getSemester()));
        }
        System.out.println("  ────────────────────────────────────────────────\n");
    }

    // Removed listUsers as it is now in UserManagementState

    private void changePassword(ConsoleContext ctx, User manager) {
        String oldPw = ctx.readLine("Current password : ");
        String newPw = ctx.readLine("New password     : ");
        try {
            manager.changePassword(oldPw, newPw);
            ctx.getFacade().saveUser(manager);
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
