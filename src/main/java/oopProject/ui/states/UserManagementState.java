package oopProject.ui.states;

import oopProject.exceptions.AcademicException;
import oopProject.models.users.User;
import oopProject.patterns.factory.UserFactory;

public class UserManagementState implements MenuState {

    private final MenuState parentState;

    public UserManagementState(MenuState parentState) {
        this.parentState = parentState;
    }

    @Override
    public void handle(ConsoleContext ctx) {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║  User Management (CRUD)                  ║");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  [1] List All Users                      ║");
        System.out.println("║  [2] Create New User                     ║");
        System.out.println("║  [3] Reset User Password                 ║");
        System.out.println("║  [4] Deactivate / Restore User           ║");
        System.out.println("║  [5] Update User Info (Faculty, etc.)    ║");
        System.out.println("║  [0] Back to Main Menu                   ║");
        System.out.println("╚══════════════════════════════════════════╝");

        int choice = ctx.readChoice("Your choice: ");

        switch (choice) {
            case 1 -> listAllUsers(ctx);
            case 2 -> createUser(ctx);
            case 3 -> resetPassword(ctx);
            case 4 -> toggleActivation(ctx);
            case 5 -> updateUserInfo(ctx);
            case 0 -> ctx.setState(parentState);
            default -> ctx.showError("Invalid option.");
        }
    }

    private void listAllUsers(ConsoleContext ctx) {
        System.out.println("\n  ── All Users (including inactive) ───────────────");
        ctx.getFacade().listAllUsers().forEach(u ->
            System.out.printf("  %-12s │ %-24s │ %-12s │ %s%n",
                u.getId(), u.getFullName(), u.getRole(),
                u.isActive() ? "ACTIVE" : "\u001B[31mINACTIVE\u001B[0m"));
        System.out.println("  ─────────────────────────────────────────────────\n");
    }

    private void createUser(ConsoleContext ctx) {
        System.out.println("\n  ── Create New User ──────────────────────────────");
        System.out.println("  [1] Student");
        System.out.println("  [2] Graduate Student");
        System.out.println("  [3] Teacher");
        System.out.println("  [4] Manager");
        System.out.println("  [5] Dean");
        System.out.println("  [6] Tech Support");
        int roleChoice = ctx.readChoice("Select Role: ");

        if (roleChoice < 1 || roleChoice > 6) {
            ctx.showError("Invalid role choice.");
            return;
        }

        String fn = ctx.readLine("First name : ");
        String ln = ctx.readLine("Last name  : ");
        String email = ctx.readLine("Email      : ");
        String pass = ctx.readLine("Password   : ");

        User newUser = null;
        try {
            switch (roleChoice) {
                case 1 -> {
                    int year = ctx.readChoice("Year [1-4]: ");
                    String major = ctx.readLine("Major: ");
                    newUser = UserFactory.createStudent(null, fn, ln, email, pass, year, major);
                }
                case 2 -> {
                    String major = ctx.readLine("Major: ");
                    String degree = ctx.readLine("Degree [MASTER, PHD]: ");
                    newUser = UserFactory.createGraduateStudent(null, fn, ln, email, pass, 1, major, 
                        "PHD".equalsIgnoreCase(degree.trim()) ? oopProject.models.research.ResearchDegree.PHD : oopProject.models.research.ResearchDegree.MASTER);
                }
                case 3 -> {
                    String title = ctx.readLine("Title (e.g. Professor, Lector): ");
                    String department = ctx.readLine("Department: ");
                    newUser = UserFactory.createTeacher(null, fn, ln, email, pass, title, department);
                }
                case 4 -> {
                    System.out.println("Available departments: DEAN_OFFICE, REGISTRAR, HR, ADMISSIONS");
                    String faculty = ctx.readLine("Department: ");
                    newUser = UserFactory.createManager(null, fn, ln, email, pass, faculty);
                }
                case 5 -> {
                    String faculty = ctx.readLine("Faculty: ");
                    String title = ctx.readLine("Title: ");
                    newUser = UserFactory.createDean(null, fn, ln, email, pass, faculty, title);
                }
                case 6 -> {
                    String dept = ctx.readLine("Department: ");
                    newUser = UserFactory.createTechSupport(null, fn, ln, email, pass, dept);
                }
            }
            if (newUser != null) {
                ctx.getFacade().saveUser(newUser); // Requires a public saveUser in Facade
                ctx.showSuccess("User created successfully. ID: " + newUser.getId());
            }
        } catch (Exception e) {
            ctx.showError(e.getMessage());
        }
    }

    private void resetPassword(ConsoleContext ctx) {
        String targetId = ctx.readLine("Target user ID : ");
        String newPass  = ctx.readLine("New password   : ");
        try {
            ctx.getFacade().adminResetPassword(ctx.getCurrentUser().getId(), targetId, newPass);
            ctx.showSuccess("Password reset for user " + targetId);
        } catch (AcademicException e) {
            ctx.showError(e.getMessage());
        }
    }

    private void updateUserInfo(ConsoleContext ctx) {
        String targetId = ctx.readLine("Target user ID : ");
        try {
            // Need a way to fetch the user. We can use facade, but facade methods might be private.
            // Let's add adminUpdateUser to AcademicFacade.
            String newFn = ctx.readLine("New First Name (leave empty to keep): ");
            String newLn = ctx.readLine("New Last Name  (leave empty to keep): ");
            String newEmail = ctx.readLine("New Email      (leave empty to keep): ");
            
            ctx.getFacade().adminUpdateUserInfo(ctx.getCurrentUser().getId(), targetId, newFn, newLn, newEmail);
            ctx.showSuccess("User info updated for " + targetId);
        } catch (AcademicException e) {
            ctx.showError(e.getMessage());
        }
    }

    private void toggleActivation(ConsoleContext ctx) {
        String targetId = ctx.readLine("Target user ID (to deactivate/restore): ");
        try {
            ctx.getFacade().adminToggleActivation(ctx.getCurrentUser().getId(), targetId);
            ctx.showSuccess("Activation toggled for " + targetId);
        } catch (AcademicException e) {
            ctx.showError(e.getMessage());
        }
    }
}
