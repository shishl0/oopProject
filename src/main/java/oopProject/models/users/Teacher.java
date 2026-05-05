package oopProject.models.users;

import oopProject.exceptions.AcademicException;
import oopProject.exceptions.SystemException;
import oopProject.models.academic.Grade;
import oopProject.utils.Validator;

import java.io.Serial;
import java.util.*;


public class Teacher extends User implements IGradeSubmitter, ICourseInstructor {

    @Serial
    private static final long serialVersionUID = 1L;

    // Teacher-specific private state
    /** Academic title displayed in rosters */
    private String title;   // e.g. "Dr.", "Prof.", "Ass. Prof."

    /** Department this teacher belongs to */
    private String department;

    
    private final Set<String> assignedCourses;

    
    private final Map<String, Map<String, double[]>> pendingScores;

    // Constructor
    
    public Teacher(String id,
                   String firstName,
                   String lastName,
                   String email,
                   String password,
                   String title,
                   String department) {

        super(id, firstName, lastName, email, password);

        if (!Validator.isNotBlank(title)) {
            throw new SystemException("Title must not be blank", "ERR_BLANK_TITLE");
        }
        if (!Validator.isNotBlank(department)) {
            throw new SystemException("Department must not be blank", "ERR_BLANK_DEPARTMENT");
        }

        this.title           = title;
        this.department      = department;
        this.assignedCourses = new LinkedHashSet<>();
        this.pendingScores   = new LinkedHashMap<>();
    }

    // User abstract method implementations
    @Override
    public String getRole() {
        return "Teacher";
    }

    /** Uses protected {@code firstName} from User — valid within hierarchy. */
    @Override
    public void printMenu() {
        System.out.println("╔═══════════════════════════════════════╗");
        System.out.printf ("║  Teacher Portal — %s %-10s  ║%n", title, firstName);
        System.out.println("╠═══════════════════════════════════════╣");
        System.out.println("║  [1] View My Courses                  ║");
        System.out.println("║  [2] View Enrolled Students           ║");
        System.out.println("║  [3] Submit Grades (all scores)       ║");
        System.out.println("║  [4] Publish to Journal               ║");
        System.out.println("║  [5] Change Password                  ║");
        System.out.println("║  [6] Research Options                 ║");
        System.out.println("║  [9] View Profile                     ║");
        System.out.println("║  [0] Logout                           ║");
        System.out.println("╚═══════════════════════════════════════╝");
    }

    // IGradeSubmitter implementation
    @Override
    public void submitAtt1(String studentId, String courseCode, double score)
            throws AcademicException {
        validateEnrollment(studentId, courseCode);
        validateScore("att1", score, 0, 30);
        getPendingEntry(courseCode, studentId)[0] = score;
        System.out.printf("[Grade] Att1=%.1f recorded for student %s in %s%n",
            score, studentId, courseCode);
    }

    @Override
    public void submitAtt2(String studentId, String courseCode, double score)
            throws AcademicException {
        validateEnrollment(studentId, courseCode);
        validateScore("att2", score, 0, 30);
        getPendingEntry(courseCode, studentId)[1] = score;
        System.out.printf("[Grade] Att2=%.1f recorded for student %s in %s%n",
            score, studentId, courseCode);
    }

    @Override
    public void submitFinalExam(String studentId, String courseCode, double score)
            throws AcademicException {
        validateEnrollment(studentId, courseCode);
        validateScore("finalExam", score, 0, 40);
        getPendingEntry(courseCode, studentId)[2] = score;
        System.out.printf("[Grade] FinalExam=%.1f recorded for student %s in %s%n",
            score, studentId, courseCode);
    }

    @Override
    public boolean hasGrade(String studentId, String courseCode, int type) {
        if (!pendingScores.containsKey(courseCode) || !pendingScores.get(courseCode).containsKey(studentId)) {
            return false;
        }
        double[] scores = getPendingEntry(courseCode, studentId);
        return !Double.isNaN(scores[type - 1]);
    }

    
    @Override
    public Grade buildGrade(String studentId, String courseCode) throws AcademicException {
        double[] scores = getPendingEntry(courseCode, studentId);
        if (Double.isNaN(scores[0]) || Double.isNaN(scores[1]) || Double.isNaN(scores[2])) {
            throw new AcademicException(
                "Cannot finalize grade: not all scores submitted for student "
                    + studentId + " in " + courseCode,
                "ERR_INCOMPLETE_GRADE"
            );
        }
        Grade grade = new Grade(courseCode, scores[0], scores[1], scores[2]);
        // Clear pending entry after successful build
        pendingScores.get(courseCode).remove(studentId);
        return grade;
    }

    // ICourseInstructor implementation
    @Override
    public void viewMyCourses() {
        System.out.println("\n─── Assigned Courses ─────────────────────────");
        if (assignedCourses.isEmpty()) {
            System.out.println("  No courses assigned yet.");
        } else {
            int i = 1;
            for (String code : assignedCourses) {
                System.out.printf("  %d. %s%n", i++, code);
            }
        }
        System.out.println("──────────────────────────────────────────────\n");
    }

    @Override
    public void viewEnrolledStudents(String courseCode) {
        // The actual student list lives in the AcademicFacade / Repository.
        // This method is a hook; the UI calls the facade which calls this after
        // fetching the list. Here we simply print the assigned-course guard.
        if (!assignedCourses.contains(courseCode)) {
            System.out.println("[Error] You are not the instructor of course: " + courseCode);
            return;
        }
        // Facade will supply the real student data; placeholder output:
        System.out.println("[Course " + courseCode + "] Enrolled students — see AcademicFacade.");
    }

    // Course assignment (called by Manager via AcademicFacade)
    
    public void assignCourse(String courseCode) {
        assignedCourses.add(courseCode);
    }

    /**
     * Package-private: removes a course assignment.
     */
    public void unassignCourse(String courseCode) {
        assignedCourses.remove(courseCode);
        pendingScores.remove(courseCode);
    }

    // Private helpers
    private void validateEnrollment(String studentId, String courseCode)
            throws AcademicException {
        if (!assignedCourses.contains(courseCode)) {
            throw new AcademicException(
                "You are not the instructor of course: " + courseCode,
                "ERR_NOT_INSTRUCTOR"
            );
        }
        // Note: Full enrollment check (student actually in course) is done
        // by AcademicFacade before delegating here.
    }

    private static void validateScore(String field, double value, double min, double max)
            throws AcademicException {
        if (value < min || value > max) {
            throw new AcademicException(
                String.format("Score '%s' must be in [%.1f, %.1f], got %.1f",
                    field, min, max, value),
                "ERR_INVALID_SCORE"
            );
        }
    }

    /** Retrieves or initializes the pending score slot [att1, att2, finalExam]. */
    private double[] getPendingEntry(String courseCode, String studentId) {
        return pendingScores
            .computeIfAbsent(courseCode, k -> new LinkedHashMap<>())
            .computeIfAbsent(studentId,  k -> new double[]{ Double.NaN, Double.NaN, Double.NaN });
    }

    // Getters
    public String getTitle()       { return title; }
    public String getDepartment()  { return department; }

    public Set<String> getAssignedCourses() {
        return Collections.unmodifiableSet(assignedCourses);
    }

    public void setTitle(String title) {
        if (!Validator.isNotBlank(title))
            throw new SystemException("Title must not be blank", "ERR_BLANK_TITLE");
        this.title = title;
    }

    public void setDepartment(String department) {
        if (!Validator.isNotBlank(department))
            throw new SystemException("Department must not be blank", "ERR_BLANK_DEPARTMENT");
        this.department = department;
    }
}
