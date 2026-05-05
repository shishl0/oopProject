package oopProject.models.users;

import oopProject.exceptions.AcademicException;
import oopProject.models.academic.Grade;
import oopProject.utils.Validator;

import java.io.Serial;
import java.util.*;


public class Student extends User implements IGradeViewer, ICourseEnrollable, IGradeReceiver {

    @Serial
    private static final long serialVersionUID = 1L;

    // Student-specific state — all private
    /** Academic year: 1 (Freshman) … 4 (Senior) */
    private int year;

    /** e.g. "Computer Science", "Information Systems" */
    private String major;

    
    private final Map<String, Integer> enrolledCourses;

    
    private final Map<String, Grade> transcript;

    // Constructor
    
    public Student(String id,
                   String firstName,
                   String lastName,
                   String email,
                   String password,
                   int year,
                   String major) {

        // Delegate to User — triggers Fail-Fast ID + field validation
        super(id, firstName, lastName, email, password);

        if (year < 1 || year > 4) {
            throw new oopProject.exceptions.SystemException(
                "Academic year must be between 1 and 4, got " + year,
                "ERR_INVALID_YEAR"
            );
        }
        if (!Validator.isNotBlank(major)) {
            throw new oopProject.exceptions.SystemException(
                "Major must not be blank", "ERR_BLANK_MAJOR"
            );
        }

        this.year            = year;
        this.major           = major;
        this.enrolledCourses = new LinkedHashMap<>();
        this.transcript      = new LinkedHashMap<>();
    }

    // User abstract method implementations
    @Override
    public String getRole() {
        return "Student";
    }

    /**
     * Uses protected {@code firstName} directly — valid access within the hierarchy.
     */
    @Override
    public void printMenu() {
        // Uses protected field 'firstName' from User — no getter needed inside hierarchy
        System.out.println("╔══════════════════════════════════╗");
        System.out.println("║   Student Portal — " + firstName + "   ║");
        System.out.println("╠══════════════════════════════════╣");
        System.out.println("║  [1] View Transcript             ║");
        System.out.println("║  [2] Register for Courses        ║");
        System.out.println("║  [3] Drop a Course               ║");
        System.out.println("║  [4] Browse University Journal   ║");
        System.out.println("║  [5] Change Password             ║");
        System.out.println("║  [6] Research Options            ║");
        System.out.println("║  [9] View Profile                ║");
        System.out.println("║  [0] Logout                      ║");
        System.out.println("╚══════════════════════════════════╝");
    }

    // IGradeViewer implementation
    @Override
    public void viewTranscript() {
        System.out.println("\n═══════════════════════ TRANSCRIPT ═══════════════════════");
        // Uses protected field 'firstName' and 'lastName' from User
        System.out.printf(" Student : %s %s  |  ID: %s  |  Major: %s  |  Year: %d%n",
            firstName, lastName, id, major, year);
        System.out.println("───────────────────────────────────────────────────────────");

        if (transcript.isEmpty()) {
            System.out.println("  No grades recorded yet.");
        } else {
            for (Grade grade : transcript.values()) {
                System.out.println("  " + grade);
            }
        }

        System.out.printf("%n  Cumulative GPA: %.2f%n", getGPA());
        System.out.println("═══════════════════════════════════════════════════════════\n");
    }

    @Override
    public double getGPA() {
        if (transcript.isEmpty()) return 0.0;

        // Weighted average: sum(gpaPoints) / count — simple unweighted for now
        // A proper weighted GPA would use course credits; hooking that in
        // requires the Course repository, which belongs in the service layer.
        return transcript.values().stream()
            .mapToDouble(Grade::getGpaPoints)
            .average()
            .orElse(0.0);
    }

    // ICourseEnrollable implementation
    @Override
    public void enrollCourse(String courseCode) throws AcademicException {
        if (enrolledCourses.containsKey(courseCode)) {
            throw new AcademicException(
                "Already enrolled in course: " + courseCode,
                "ERR_ALREADY_ENROLLED"
            );
        }
        // NOTE: The actual credit count for the course is fetched by the service
        // layer (AcademicFacade) before calling this method; we receive an int here
        // via the overloaded internal method below.
        // The public interface method adds with a default placeholder of 3 credits.
        // Real usage: facade calls enrollCourseWithCredits(code, credits).
        enrollCourseWithCredits(courseCode, 3);
    }

    
    @Override
    public void enrollCourseWithCredits(String courseCode, int credits) throws AcademicException {
        int currentLoad = getCurrentSemesterCredits();
        if (!Validator.isWithinSemesterLimit(currentLoad + credits)) {
            throw new AcademicException(
                String.format("Cannot enroll: would exceed 21-credit semester limit. " +
                              "Current load: %d, course credits: %d", currentLoad, credits),
                "ERR_CREDIT_LIMIT_EXCEEDED"
            );
        }
        enrolledCourses.put(courseCode, credits);
    }

    @Override
    public void dropCourse(String courseCode) throws AcademicException {
        if (!enrolledCourses.containsKey(courseCode)) {
            throw new AcademicException(
                "Not enrolled in course: " + courseCode,
                "ERR_NOT_ENROLLED"
            );
        }
        enrolledCourses.remove(courseCode);
    }

    @Override
    public int getCurrentSemesterCredits() {
        return enrolledCourses.values().stream().mapToInt(Integer::intValue).sum();
    }

    @Override
    public boolean isEnrolledIn(String courseCode) {
        return enrolledCourses.containsKey(courseCode);
    }

    // Grade recording — called by service layer, not by student directly
    // (package-private to prevent UI from bypassing IGradeSubmitter)
    
    @Override
    public void recordGrade(Grade grade) {
        transcript.put(grade.getCourseCode(), grade);
    }

    // Getters for Student-specific fields
    public int getYear()   { return year; }
    public String getMajor(){ return major; }

    /** Returns an unmodifiable view of enrolled courses. */
    public Map<String, Integer> getEnrolledCourses() {
        return Collections.unmodifiableMap(enrolledCourses);
    }

    /** Returns an unmodifiable view of the full transcript. */
    public Map<String, Grade> getTranscript() {
        return Collections.unmodifiableMap(transcript);
    }

    public void setYear(int year) {
        if (year < 1 || year > 4) throw new oopProject.exceptions.SystemException(
            "Year must be 1–4", "ERR_INVALID_YEAR");
        this.year = year;
    }

    public void setMajor(String major) {
        if (!Validator.isNotBlank(major)) throw new oopProject.exceptions.SystemException(
            "Major must not be blank", "ERR_BLANK_MAJOR");
        this.major = major;
    }
}
