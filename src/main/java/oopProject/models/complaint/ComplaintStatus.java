package oopProject.models.complaint;

/**
 * Lifecycle states of a {@link Complaint}.
 */
public enum ComplaintStatus {
    OPEN        ("Open — awaiting assignment"),
    IN_PROGRESS ("In Progress — being handled"),
    RESOLVED    ("Resolved"),
    REJECTED    ("Rejected — outside scope");

    private final String description;

    ComplaintStatus(String description) { this.description = description; }

    public String getDescription() { return description; }

    @Override public String toString() { return description; }
}
