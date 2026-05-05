package oopProject.models.academic;

import oopProject.exceptions.AcademicException;

import java.io.Serial;
import java.io.Serializable;


public final class Grade implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final double ATT_MAX         = 30.0;
    private static final double FINAL_MAX        = 40.0;
    private static final double ADMISSION_MIN    = 30.0;   // att1+att2 threshold
    private static final double FINAL_FAIL_BELOW = 20.0;   // critical fail threshold

    private final String courseCode;
    private final double att1;
    private final double att2;
    private final double finalExam;

    // Derived fields — computed once at construction
    private final double total;
    private final String letterGrade;
    private final boolean admittedToFinal;
    private final boolean retake;

    // Constructor — Fail-Fast, all rules evaluated eagerly
    
    public Grade(String courseCode, double att1, double att2, double finalExam)
            throws AcademicException {

        validateScore("att1", att1, 0, ATT_MAX);
        validateScore("att2", att2, 0, ATT_MAX);
        validateScore("finalExam", finalExam, 0, FINAL_MAX);

        this.courseCode = courseCode;
        this.att1       = att1;
        this.att2       = att2;
        this.finalExam  = finalExam;

        this.admittedToFinal = (att1 + att2) >= ADMISSION_MIN;
        this.retake          = !admittedToFinal || finalExam < FINAL_FAIL_BELOW;
        this.total           = retake ? 0.0 : att1 + att2 + finalExam;
        this.letterGrade     = computeLetterGrade();
    }

    // Grade computation
    private String computeLetterGrade() {
        if (retake) return "F";
        if (total >= 90) return "A";
        if (total >= 85) return "A-";
        if (total >= 80) return "B+";
        if (total >= 75) return "B";
        if (total >= 70) return "B-";
        if (total >= 65) return "C+";
        if (total >= 60) return "C";
        if (total >= 55) return "C-";
        if (total >= 50) return "D+";
        if (total >= 45) return "D";
        return "F";
    }

    /**
     * Converts the letter grade to a GPA point (4.0 scale).
     */
    public double getGpaPoints() {
        return switch (letterGrade) {
            case "A"  -> 4.0;
            case "A-" -> 3.67;
            case "B+" -> 3.33;
            case "B"  -> 3.0;
            case "B-" -> 2.67;
            case "C+" -> 2.33;
            case "C"  -> 2.0;
            case "C-" -> 1.67;
            case "D+" -> 1.33;
            case "D"  -> 1.0;
            default   -> 0.0; // F
        };
    }

    // Validation helper
    private static void validateScore(String field, double value, double min, double max)
            throws AcademicException {
        if (value < min || value > max) {
            throw new AcademicException(
                String.format("Score '%s' must be in [%.1f, %.1f], got %.1f", field, min, max, value),
                "ERR_INVALID_SCORE"
            );
        }
    }

    // Getters (value object — all final)
    public String getCourseCode()       { return courseCode; }
    public double getAtt1()             { return att1; }
    public double getAtt2()             { return att2; }
    public double getFinalExam()        { return finalExam; }
    public double getTotal()            { return total; }
    public String getLetterGrade()      { return letterGrade; }
    public boolean isAdmittedToFinal()  { return admittedToFinal; }
    public boolean isRetake()           { return retake; }

    @Override
    public String toString() {
        return String.format(
            "Course: %-8s | Att1: %5.1f | Att2: %5.1f | Final: %5.1f | Total: %5.1f | Grade: %-2s%s",
            courseCode, att1, att2, finalExam, total, letterGrade,
            retake ? " [RETAKE]" : ""
        );
    }
}
