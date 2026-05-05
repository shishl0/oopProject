package oopProject.ui.states;

import oopProject.exceptions.AcademicException;
import oopProject.models.academic.Course;
import oopProject.models.research.IResearcher;
import oopProject.models.research.ResearchPaper;
import oopProject.models.research.ResearcherDecorator;
import oopProject.models.users.User;
import oopProject.patterns.strategy.BibtexFormat;
import oopProject.patterns.strategy.PlainTextFormat;

import java.util.List;


class StudentMenuState implements MenuState {

    private static final String GREEN  = "\u001B[32m";
    private static final String CYAN   = "\u001B[36m";
    private static final String RESET  = "\u001B[0m";

    @Override
    public void handle(ConsoleContext ctx) {
        User student = ctx.getCurrentUser();
        student.printMenu();    // polymorphic: prints Student portal header

        // Append research option only when user is a researcher
        if (student instanceof IResearcher r) {
            System.out.println(CYAN + "  ── Researcher (" + r.getPublications().size()
                + " papers | H-Index: " + r.calculateHIndex() + ") ────" + RESET);
        }

        int choice = ctx.readChoice("Your choice: ");

        switch (choice) {
            case 1 -> viewTranscript(ctx, student);
            case 2 -> registerCourse(ctx, student);
            case 3 -> dropCourse(ctx, student);
            case 4 -> ctx.getJournal().printHistory();
            case 5 -> changePassword(ctx, student);
            case 6 -> {
                if (student instanceof IResearcher researcher) {
                    handleResearch(ctx, researcher, student);
                } else {
                    ctx.showError("Research options not available. Wrap your account with a ResearcherDecorator first.");
                }
            }
            case 9 -> student.viewProfile();
            case 0 -> logout(ctx);
            default -> ctx.showError("Invalid option. Choose from the menu above.");
        }
    }

    private void viewTranscript(ConsoleContext ctx, User student) {
        try {
            ctx.getFacade().generateTranscript(student.getId());
        } catch (AcademicException e) {
            ctx.showError(e.getMessage());
        }
    }

    private void registerCourse(ConsoleContext ctx, User student) {
        listCourses(ctx);
        String code = ctx.readLine("Enter course code to enroll: ").toUpperCase();
        try {
            ctx.getFacade().registerStudentForCourse(student.getId(), code);
            ctx.showSuccess("Successfully enrolled in " + code);
        } catch (AcademicException e) {
            ctx.showError(e.getMessage());
        }
    }

    private void dropCourse(ConsoleContext ctx, User student) {
        String code = ctx.readLine("Enter course code to drop: ").toUpperCase();
        try {
            ctx.getFacade().dropStudentFromCourse(student.getId(), code);
            ctx.showSuccess("Dropped course " + code);
        } catch (AcademicException e) {
            ctx.showError(e.getMessage());
        }
    }

    private void listCourses(ConsoleContext ctx) {
        List<Course> courses = ctx.getFacade().listCourses();
        System.out.println("\n  ── Available Courses ──────────────────────────────");
        if (courses.isEmpty()) {
            System.out.println("  (No courses available)");
        } else {
            courses.forEach(c -> System.out.printf(
                "  %-8s │ %-32s │ %d cr │ %s%n",
                c.getCourseCode(), c.getName(), c.getCredits(), c.getSemester()));
        }
        System.out.println("  ───────────────────────────────────────────────────\n");
    }

    private void changePassword(ConsoleContext ctx, User student) {
        String oldPw = ctx.readLine("Current password : ");
        String newPw = ctx.readLine("New password     : ");
        try {
            student.changePassword(oldPw, newPw);
            ctx.getFacade().saveUser(student);
            ctx.showSuccess("Password changed successfully.");
        } catch (Exception e) {
            ctx.showError(e.getMessage());
        }
    }

    private void handleResearch(ConsoleContext ctx, IResearcher researcher, User user) {
        System.out.println("\n  ══ Research Portal ════════════════════════════");
        System.out.println("  [1] Publish a Research Paper");
        System.out.println("  [2] View All Publications");
        System.out.println("  [3] Calculate H-Index");
        System.out.println("  [0] Back");
        System.out.println("  ═══════════════════════════════════════════════\n");

        int choice = ctx.readChoice("Research choice: ");
        switch (choice) {
            case 1 -> publishPaper(ctx, researcher, user);
            case 2 -> viewPublications(ctx, researcher);
            case 3 -> {
                int h = researcher.calculateHIndex();
                ctx.showSuccess("Your H-Index: " + h
                    + "  (" + researcher.getPublications().size() + " total papers)");
            }
            case 0 -> { /* back */ }
            default -> ctx.showError("Invalid option.");
        }
    }

    private void publishPaper(ConsoleContext ctx, IResearcher researcher, User user) {
        System.out.println("\n  ── New Research Paper ──────────────────────────");
        String title   = ctx.readLine("Title          : ");
        String authors = ctx.readLine("Authors (comma): ");
        String journal = ctx.readLine("Journal        : ");

        int year = 0;
        while (year < 1900 || year > 2100) {
            String raw = ctx.readLine("Year           : ");
            try { year = Integer.parseInt(raw); }
            catch (NumberFormatException e) { ctx.showError("Enter a valid year (e.g. 2024)."); }
        }

        String fmt = ctx.readLine("Format [1=BibTeX, 2=PlainText]: ");
        var format = "2".equals(fmt.trim()) ? new PlainTextFormat() : new BibtexFormat();

        List<String> authorList = List.of(authors.split(","))
            .stream().map(String::trim).filter(s -> !s.isBlank()).toList();

        try {
            ResearchPaper paper = new ResearchPaper(title, authorList, journal, year, format);
            researcher.publishPaper(paper);
            ctx.getFacade().saveUser(user);
            System.out.println(CYAN + "\n  ── Citation Preview ────────────────────────");
            System.out.println(paper.cite());
            System.out.println("  ────────────────────────────────────────────\n" + RESET);
            ctx.showSuccess("Paper published! Use H-Index option to track impact.");
        } catch (Exception e) {
            ctx.showError(e.getMessage());
        }
    }

    private void viewPublications(ConsoleContext ctx, IResearcher researcher) {
        var pubs = researcher.getPublications();
        System.out.println("\n  ── Publications (" + pubs.size() + ") ──────────────────────────");
        if (pubs.isEmpty()) {
            System.out.println("  (No papers published yet)");
        } else {
            for (int i = 0; i < pubs.size(); i++) {
                System.out.printf("  [%d] %s%n", i + 1, pubs.get(i));
            }
        }
        System.out.println("  ──────────────────────────────────────────────\n");
    }

    private void logout(ConsoleContext ctx) {
        System.out.println(GREEN + "\n  Logged out. See you next time! 👋" + RESET);
        ctx.clearCurrentUser();
        ctx.setState(new AuthMenuState());
    }
}
