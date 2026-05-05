package oopProject.utils;

import java.util.regex.Pattern;


public final class Validator {

    /** Regex: 2-digit year, 2 uppercase letters (role code), 6 digits */
    private static final Pattern ID_PATTERN =
            Pattern.compile("^\\d{2}[A-Z]{2}\\d{6}$");

    /** Role codes recognized by the system */
    public static final String ROLE_STUDENT          = "ST";
    public static final String ROLE_GRADUATE_STUDENT = "GS";
    public static final String ROLE_TEACHER          = "TE";
    public static final String ROLE_MANAGER          = "MN";
    public static final String ROLE_ADMIN            = "AD";
    public static final String ROLE_DEAN             = "DN";
    public static final String ROLE_TECH_SUPPORT     = "TS";

    // Not instantiable
    private Validator() {
        throw new UnsupportedOperationException("Validator is a utility class");
    }

    
    public static boolean isValidId(String id) {
        if (id == null) return false;
        return ID_PATTERN.matcher(id).matches();
    }

    
    public static boolean isValidCredits(int credits) {
        return credits > 0 && credits <= 6; // max 6 credits per single course
    }

    
    public static boolean isWithinSemesterLimit(int totalCredits) {
        return totalCredits <= 21;
    }

    /**
     * Validates a grade value (0–100 inclusive).
     */
    public static boolean isValidGrade(double grade) {
        return grade >= 0.0 && grade <= 100.0;
    }

    /**
     * Quick non-blank string guard.
     */
    public static boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }
}
