package oopProject.ui.states;

import oopProject.exceptions.AcademicException;
import oopProject.models.users.Dean;
import oopProject.models.users.GraduateStudent;
import oopProject.models.users.Manager;
import oopProject.models.users.Student;
import oopProject.models.users.Teacher;
import oopProject.models.users.Admin;
import oopProject.models.users.TechSupportSpecialist;
import oopProject.models.users.User;


class AuthMenuState implements MenuState {

    private static final String CYAN  = "\u001B[36m";
    private static final String RESET = "\u001B[0m";

    @Override
    public void handle(ConsoleContext ctx) {
        printBanner();
        int choice = ctx.readChoice("Choose [1=Login, 0=Exit]: ");

        switch (choice) {
            case 1  -> doLogin(ctx);
            case 0  -> {
                System.out.println("\n  Goodbye! \uD83C\uDF93");
                ctx.stop();
            }
            default -> ctx.showError("Invalid option. Please enter 1 or 0.");
        }
    }

    private void doLogin(ConsoleContext ctx) {
        String id       = ctx.readLine("Enter your ID   : ");
        String password = ctx.readLine("Enter password  : ");

        try {
            User user = ctx.getFacade().login(id, password);
            ctx.setCurrentUser(user);
            ctx.showSuccess("Welcome, " + user.getFullName() + "! [" + user.getRole() + "]");

            // Route to role-specific menu state
            // NOTE: Dean extends Manager → must check Dean FIRST
            if (user instanceof GraduateStudent) {
                ctx.setState(new StudentMenuState());   // GraduateStudent uses same menu + extra options
            } else if (user instanceof Student) {
                ctx.setState(new StudentMenuState());
            } else if (user instanceof Teacher) {
                ctx.setState(new TeacherMenuState());
            } else if (user instanceof Dean) {
                ctx.setState(new DeanMenuState());
            } else if (user instanceof Manager) {
                ctx.setState(new ManagerMenuState());
            } else if (user instanceof Admin) {
                ctx.setState(new AdminMenuState());
            } else if (user instanceof TechSupportSpecialist) {
                ctx.setState(new TechSupportMenuState());
            } else {
                ctx.showError("No menu available for role: " + user.getRole());
                ctx.clearCurrentUser();
            }

        } catch (AcademicException e) {
            ctx.showError(e.getMessage());
        }
    }

    private void printBanner() {
        System.out.println(CYAN);
        System.out.println("  ╔══════════════════════════════════════════════╗");
        System.out.println("  ║      КБТУ — University Management System     ║");
        System.out.println("  ║              Main Menu                       ║");
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.println("  ║   [1] Login                                  ║");
        System.out.println("  ║   [0] Exit                                   ║");
        System.out.println("  ╚══════════════════════════════════════════════╝");
        System.out.println(RESET);
    }
}
