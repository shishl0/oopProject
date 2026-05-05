package oopProject.models.users;

import oopProject.exceptions.AcademicException;
import oopProject.exceptions.SystemException;
import oopProject.utils.Validator;

import java.io.Serial;
import java.util.*;


public class Manager extends User implements ICourseManager, IUserManageable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String faculty;

    
    private final Set<String> managedCourseCodes;

    // Constructor
    public Manager(String id,
                   String firstName,
                   String lastName,
                   String email,
                   String password,
                   String faculty) {
        super(id, firstName, lastName, email, password);
        if (!Validator.isNotBlank(faculty)) {
            throw new SystemException("Faculty must not be blank", "ERR_BLANK_FACULTY");
        }
        this.faculty            = faculty;
        this.managedCourseCodes = new LinkedHashSet<>();
    }

    // User abstract implementations
    @Override
    public String getRole() { return "Manager"; }

    @Override
    public void printMenu() {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.printf ("║  Manager Portal — %-17s║%n", firstName + "  ");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║  [1] Create Course                   ║");
        System.out.println("║  [2] Assign Teacher to Course        ║");
        System.out.println("║  [3] List All Courses                ║");
        System.out.println("║  [4] Manage Users (CRUD)             ║");
        System.out.println("║  [5] Change Password                 ║");
        System.out.println("║  [7] Edit Course                     ║");
        System.out.println("║  [9] View Profile                    ║");
        System.out.println("║  [0] Logout                          ║");
        System.out.println("╚══════════════════════════════════════╝");
    }

    // IUserManageable implementation
    @Override
    public String getAdminLevel() {
        return "MANAGER_LEVEL";
    }

    @Override
    public void logAdminAction(String action) {
        // Just log to console or logger, Manager doesn't have an auditLog list yet, but we can print it
        System.out.println("  [MANAGER AUDIT] " + getFullName() + ": " + action);
    }

    // ICourseManager implementation
    @Override
    public void createCourse(String courseCode, String name, int credits)
            throws AcademicException {
        if (!Validator.isValidCredits(credits)) {
            throw new AcademicException(
                "Credits must be in [1,6], got " + credits, "ERR_INVALID_CREDITS");
        }
        if (!Validator.isNotBlank(courseCode) || !Validator.isNotBlank(name)) {
            throw new AcademicException("Course code and name must not be blank",
                "ERR_BLANK_COURSE_FIELD");
        }
        managedCourseCodes.add(courseCode);
        System.out.printf("[Manager] Course created: [%s] %s (%d cr) — faculty: %s%n",
            courseCode, name, credits, faculty);
    }

    @Override
    public void assignTeacher(String teacherId, String courseCode)
            throws AcademicException {
        if (!Validator.isNotBlank(teacherId) || !Validator.isNotBlank(courseCode)) {
            throw new AcademicException("Teacher ID and course code must not be blank",
                "ERR_BLANK_FIELD");
        }
        System.out.printf("[Manager] Teacher %s assigned to course %s.%n", teacherId, courseCode);
    }

    @Override
    public List<String> listAllCourses() {
        return Collections.unmodifiableList(new ArrayList<>(managedCourseCodes));
    }

    // Getters / setters
    public String getFaculty() { return faculty; }

    public void setFaculty(String faculty) {
        if (!Validator.isNotBlank(faculty))
            throw new SystemException("Faculty must not be blank", "ERR_BLANK_FACULTY");
        this.faculty = faculty;
    }
}
