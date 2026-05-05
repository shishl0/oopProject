package oopProject.models.users;

import java.io.Serial;
import java.util.List;


public class Dean extends Manager {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String title; // e.g. "Dean of Faculty of Engineering"

    public Dean(String id,
                String firstName,
                String lastName,
                String email,
                String password,
                String faculty,
                String title) {
        super(id, firstName, lastName, email, password, faculty);
        this.title = (title != null && !title.isBlank()) ? title : "Dean";
    }

    @Override
    public String getRole() { return "Dean"; }

    @Override
    public void printMenu() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.printf ("║  Dean Portal — %-25s║%n", firstName + "  ");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  [1] Create Course                       ║");
        System.out.println("║  [2] Assign Teacher to Course            ║");
        System.out.println("║  [3] List All Courses                    ║");
        System.out.println("║  [4] Faculty Report (Students & GPA)     ║");
        System.out.println("║  [5] Manage Users (CRUD)                 ║");
        System.out.println("║  [6] Change Password                     ║");
        System.out.println("║  [7] Edit Course                         ║");
        System.out.println("║  [9] View Profile                        ║");
        System.out.println("║  [0] Logout                              ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    
    public void printFacultyReport(int totalStudents, double avgGpa,
                                   int courseCount, int teacherCount) {
        System.out.println("\n  ══ Faculty Report — " + getFaculty() + " ══════════════");
        System.out.println("  Title     : " + title);
        System.out.printf ("  Students  : %d%n", totalStudents);
        System.out.printf ("  Avg GPA   : %.2f%n", avgGpa);
        System.out.printf ("  Courses   : %d%n", courseCount);
        System.out.printf ("  Teachers  : %d%n", teacherCount);
        System.out.println("  ═══════════════════════════════════════════\n");
    }

    public String getTitle() { return title; }
}
