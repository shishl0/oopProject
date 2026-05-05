package oopProject;

import oopProject.db.Database;
import oopProject.exceptions.AcademicException;
import oopProject.models.academic.Course;
import oopProject.models.users.Student;
import oopProject.models.users.Teacher;
import oopProject.models.users.Admin;
import oopProject.models.users.Manager;
import oopProject.patterns.factory.UserFactory;
import oopProject.services.AcademicFacade;
import oopProject.services.UniversityJournal;
import oopProject.ui.states.ConsoleContext;
import oopProject.utils.Logger;


public class Main {

    public static void main(String[] args) {
        Logger log = Logger.getInstance();
        log.info("=== University Management System starting ===");

        // 1. Singletons
        Database          db      = Database.getInstance();
        UniversityJournal journal = UniversityJournal.getInstance();
        AcademicFacade    facade  = new AcademicFacade(db, journal);

        // 2. Seed demo data on first run
        seedIfEmpty(db, facade, log);

        // 3. Build multi-session context
        java.util.List<ConsoleContext> sessions = new java.util.ArrayList<>();
        sessions.add(new ConsoleContext(facade, journal));
        int current = 0;

        // 4. Multi-Session Manager Loop
        System.out.println("\n\u001B[36m  System ready. Type your credentials to begin.\u001B[0m");
        System.out.println("\u001B[35m  [TIP] You can type '/switch' at any prompt to manage concurrent sessions!\u001B[0m\n");

        java.util.Scanner globalScanner = new java.util.Scanner(System.in);
        try {
            while (true) {
                if (sessions.isEmpty()) break;
                ConsoleContext ctx = sessions.get(current);

                try {
                    if (ctx.isRunning()) {
                        ctx.execute();
                    } else {
                        sessions.remove(current);
                        if (sessions.isEmpty()) break;
                        current = 0;
                    }
                } catch (oopProject.exceptions.SwitchSessionException e) {
                    System.out.println("\n\u001B[35m  === CONCURRENT SESSION MANAGER ===\u001B[0m");
                    for (int i = 0; i < sessions.size(); i++) {
                        oopProject.models.users.User u = sessions.get(i).getCurrentUser();
                        String name = (u == null) ? "Guest (Login Screen)" : u.getFullName() + " [" + u.getRole() + "]";
                        String marker = (i == current) ? " * " : "   ";
                        System.out.println(marker + "[" + (i + 1) + "] Session " + (i + 1) + " -> " + name);
                    }
                    System.out.println("   [N] Start New Session");
                    System.out.println("   [B] Back to current session");
                    System.out.print("  Select option: ");
                    
                    String choice = globalScanner.nextLine().trim().toUpperCase();
                    if (choice.equals("N")) {
                        sessions.add(new ConsoleContext(facade, journal));
                        current = sessions.size() - 1;
                        System.out.println("  \u001B[32mSwitched to new Session " + (current + 1) + "\u001B[0m\n");
                    } else if (choice.equals("B")) {
                        System.out.println("  \u001B[32mResuming Session " + (current + 1) + "...\u001B[0m\n");
                    } else {
                        try {
                            int idx = Integer.parseInt(choice) - 1;
                            if (idx >= 0 && idx < sessions.size()) {
                                current = idx;
                                System.out.println("  \u001B[32mSwitched to Session " + (current + 1) + "\u001B[0m\n");
                            }
                        } catch (NumberFormatException ignored) {}
                    }
                }
            }
        } finally {
            // 5. Persist on exit
            db.commit();
            log.info("=== University Management System shut down cleanly ===");
        }
    }

    // Seed
    private static void seedIfEmpty(Database db, AcademicFacade facade, Logger log) {
        // Only seed when database is completely empty (first ever run)
        if (!db.getActiveUsers().isEmpty()) {
            log.info("Seed: existing data found — skipping seed.");
            return;
        }

        log.info("Seed: empty database detected — creating demo data...");

        try {
            Admin admin = UserFactory.createAdmin(
                "26AD000001", "System", "Admin", "admin@kbtu.kz", "admin123", "SUPER"
            );

            Manager manager = UserFactory.createManager(
                "26MN000001", "Zhan", "Manager", "manager@kbtu.kz", "manager123", "SITE"
            );

            Student student = UserFactory.createStudent(
                "26ST000001",
                "Aibek",
                "Akhmetov",
                "aibek@kbtu.kz",
                "student123",
                2,
                "Computer Science"
            );

            Teacher teacher = UserFactory.createTeacher(
                "26TE000001",
                "Dinara",
                "Seitkali",
                "dinara@kbtu.kz",
                "teacher123",
                "Dr.",
                "Computer Science"
            );

            Course cs101 = new Course("CS101", "Intro to Programming", 3, "Spring-2026");
            cs101.setInstructorId(teacher.getId());
            cs101.setDescription("Fundamentals of OOP and problem solving.");

            Course cs201 = new Course("CS201", "Data Structures", 4, "Spring-2026");
            cs201.setInstructorId(teacher.getId());

            // Assign courses to teacher
            teacher.assignCourse("CS101");
            teacher.assignCourse("CS201");

            // Pre-enroll student in CS101 so transcript demo works immediately
            student.enrollCourseWithCredits("CS101", 3);

            // Persist everything
            facade.saveUser(admin);
            facade.saveUser(manager);
            facade.saveUser(student);
            facade.saveUser(teacher);
            facade.saveCourse(cs101);
            facade.saveCourse(cs201);
            db.commit();

            log.info("Seed: created admin, manager, student, teacher, courses CS101/CS201.");
            System.out.println("\u001B[33m");
            System.out.println("  ┌──────────────────────────────────────────────────┐");
            System.out.println("  │             DEMO CREDENTIALS (first run)          │");
            System.out.println("  ├──────────────────────────────────────────────────┤");
            System.out.println("  │  Admin     ID: 26AD000001  pw: admin123           │");
            System.out.println("  │  Manager   ID: 26MN000001  pw: manager123         │");
            System.out.println("  │  Student   ID: 26ST000001  pw: student123         │");
            System.out.println("  │  Teacher   ID: 26TE000001  pw: teacher123         │");
            System.out.println("  │  Courses: CS101 (3cr), CS201 (4cr)                │");
            System.out.println("  └──────────────────────────────────────────────────┘");
            System.out.println("\u001B[0m");

        } catch (AcademicException e) {
            log.error("Seed failed: " + e.getMessage());
        }
    }
}
