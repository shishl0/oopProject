package oopProject.models.academic;

import oopProject.exceptions.AcademicException;
import oopProject.exceptions.SystemException;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;


public final class Course implements Serializable, Cloneable {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final int MAX_CREDITS = 6;
    private static final int MIN_CREDITS = 1;

    private final String courseCode;   // immutable PK
    private String name;
    private String description;
    private int credits;
    private String instructorId;       // FK to Teacher
    private String semester;           // e.g. "Fall-2025"
    private boolean active;

    // Constructor — Fail-Fast
    public Course(String courseCode, String name, int credits, String semester) throws AcademicException {
        if (credits < MIN_CREDITS || credits > MAX_CREDITS) {
            throw new AcademicException("Credits must be in [" + MIN_CREDITS + ", " + MAX_CREDITS + "]", "ERR_INVALID_CREDITS");
        }
        this.courseCode = Objects.requireNonNull(courseCode);
        this.name = Objects.requireNonNull(name);
        this.credits = credits;
        this.semester = Objects.requireNonNull(semester);
        this.active = true;
        this.description = "";
        this.instructorId = null;
    }
    @Override
    public Course clone() {
        try {
            return (Course) super.clone();
        } catch (CloneNotSupportedException e) {
            // Course implements Cloneable so this branch is unreachable
            throw new SystemException("Clone failed for Course: " + courseCode, "ERR_CLONE", e);
        }
    }

    // Getters
    public String getCourseCode()  { return courseCode; }
    public String getName()        { return name; }
    public String getDescription() { return description; }
    public int getCredits()        { return credits; }
    public String getInstructorId(){ return instructorId; }
    public String getSemester()    { return semester; }
    public boolean isActive()      { return active; }

    // Setters — kept public so AcademicFacade (different package) can mutate
    // after performing its own authorization check
    public void setName(String name)               { this.name = Objects.requireNonNull(name); }
    public void setDescription(String description) { this.description = description; }
    public void setInstructorId(String id)         { this.instructorId = id; }
    public void setSemester(String semester)       { this.semester = Objects.requireNonNull(semester); }
    public void setCredits(int credits) throws AcademicException {
        if (credits < MIN_CREDITS || credits > MAX_CREDITS) {
            throw new AcademicException("Credits must be in [" + MIN_CREDITS + ", " + MAX_CREDITS + "]", "ERR_INVALID_CREDITS");
        }
        this.credits = credits;
    }
    public void deactivate()                       { this.active = false; }

    @Override
    public String toString() {
        return String.format("[%s] %s | %d credits | %s | instructor=%s",
            courseCode, name, credits, semester,
            instructorId != null ? instructorId : "UNASSIGNED");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course c)) return false;
        return courseCode.equals(c.courseCode) && semester.equals(c.semester);
    }

    @Override
    public int hashCode() {
        return Objects.hash(courseCode, semester);
    }
}
