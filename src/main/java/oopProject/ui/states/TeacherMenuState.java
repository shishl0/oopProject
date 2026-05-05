package oopProject.ui.states;

import oopProject.exceptions.AcademicException;
import oopProject.models.research.IResearcher;
import oopProject.models.research.ResearchPaper;
import oopProject.models.users.User;
import oopProject.patterns.strategy.BibtexFormat;
import oopProject.patterns.strategy.PlainTextFormat;

import java.util.List;


class TeacherMenuState implements MenuState {

    private static final String GREEN = "\u001B[32m";
    private static final String CYAN  = "\u001B[36m";
    private static final String RESET = "\u001B[0m";

    @Override
    public void handle(ConsoleContext ctx) {
        User teacher = ctx.getCurrentUser();
        teacher.printMenu();    // polymorphic: Teacher portal header

        if (teacher instanceof IResearcher r) {
            System.out.println(CYAN + "  ── Researcher (" + r.getPublications().size()
                + " papers | H-Index: " + r.calculateHIndex() + ") ────" + RESET);
        }

        int choice = ctx.readChoice("Your choice: ");

        switch (choice) {
            case 1 -> viewCourses(ctx, teacher);
            case 2 -> viewStudents(ctx, teacher);
            case 3 -> submitGrades(ctx, teacher);
            case 4 -> publishNews(ctx, teacher);
            case 5 -> changePassword(ctx, teacher);
            case 6 -> {
                if (teacher instanceof IResearcher researcher) {
                    handleResearch(ctx, researcher, teacher);
                } else {
                    ctx.showError("Research options not available. Wrap this account with ResearcherDecorator.");
                }
            }
            case 9 -> teacher.viewProfile();
            case 0 -> logout(ctx);
            default -> ctx.showError("Invalid option. Choose from the menu above.");
        }
    }

    private void viewCourses(ConsoleContext ctx, User teacher) {
        try {
            ctx.getFacade().showTeacherCourses(teacher.getId());
        } catch (AcademicException e) {
            ctx.showError(e.getMessage());
        }
    }

    private void viewStudents(ConsoleContext ctx, User teacher) {
        String courseCode = ctx.readLine("Enter course code: ").toUpperCase();
        try {
            ctx.getFacade().showEnrolledStudents(teacher.getId(), courseCode);
        } catch (AcademicException e) {
            ctx.showError(e.getMessage());
        }
    }

    private void submitGrades(ConsoleContext ctx, User teacher) {
        System.out.println("\n  ── Submit Grades ───────────────────────────────");
        System.out.println("  КБТУ rules: att1+att2≥30 for final admission; final<20 → F");
        System.out.println("  ────────────────────────────────────────────────");
        String studentId  = ctx.readLine("Student ID    : ");
        String courseCode = ctx.readLine("Course code   : ").toUpperCase();

        System.out.println("  [1] First Attestation (Att1)");
        System.out.println("  [2] Second Attestation (Att2)");
        System.out.println("  [3] Final Exam");
        int type = ctx.readChoice("Select part to grade [1-3]: ");

        if (type < 1 || type > 3) {
            ctx.showError("Invalid part. Choose 1, 2, or 3.");
            return;
        }

        double score = ctx.readDouble("Score: ");

        try {
            ctx.getFacade().submitPartialGrade(teacher.getId(), studentId, courseCode, type, score);
            ctx.showSuccess("Grade submitted successfully for student " + studentId);
        } catch (AcademicException e) {
            ctx.showError(e.getMessage());
        }
    }

    private void publishNews(ConsoleContext ctx, User teacher) {
        String news = ctx.readLine("Enter announcement: ");
        ctx.getJournal().notifyObservers("📢 [" + teacher.getFullName() + "]: " + news);
        ctx.showSuccess("Announcement published to "
            + ctx.getJournal().getSubscriberCount() + " subscriber(s).");
    }

    private void changePassword(ConsoleContext ctx, User teacher) {
        String oldPw = ctx.readLine("Current password : ");
        String newPw = ctx.readLine("New password     : ");
        try {
            teacher.changePassword(oldPw, newPw);
            ctx.getFacade().saveUser(teacher);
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
            case 2 -> viewPublications(researcher);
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
        String fmt    = ctx.readLine("Format [1=BibTeX, 2=PlainText]: ");
        var format    = "2".equals(fmt.trim()) ? new PlainTextFormat() : new BibtexFormat();
        List<String> authorList = List.of(authors.split(","))
            .stream().map(String::trim).filter(s -> !s.isBlank()).toList();
        try {
            ResearchPaper paper = new ResearchPaper(title, authorList, journal, year, format);
            researcher.publishPaper(paper);
            ctx.getFacade().saveUser(user);
            System.out.println(CYAN + "\n  ── Citation Preview ────────────────────────");
            System.out.println(paper.cite());
            System.out.println("  ────────────────────────────────────────────\n" + RESET);
            ctx.showSuccess("Paper published!");
        } catch (Exception e) {
            ctx.showError(e.getMessage());
        }
    }

    private void viewPublications(IResearcher researcher) {
        var pubs = researcher.getPublications();
        System.out.println("\n  ── Publications (" + pubs.size() + ") ──────────────────────────");
        if (pubs.isEmpty()) {
            System.out.println("  (No papers published yet)");
        } else {
            for (int i = 0; i < pubs.size(); i++) {
                System.out.printf("  [%d] %s%n", i + 1, pubs.get(i));
            }
        }
        System.out.println();
    }

    private void logout(ConsoleContext ctx) {
        System.out.println(GREEN + "\n  Logged out. See you next time! 👋" + RESET);
        ctx.clearCurrentUser();
        ctx.setState(new AuthMenuState());
    }
}
