package oopProject.models.users;

import java.io.Serial;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class TechSupportSpecialist extends Employee implements IComplaintHandler {

    @Serial
    private static final long serialVersionUID = 1L;

    /** IDs of complaints currently assigned to this specialist. */
    private final List<String> assignedComplaintIds;
    /** Local action log for audit. */
    private final List<String> supportLog;

    public TechSupportSpecialist(String id,
                                 String firstName,
                                 String lastName,
                                 String email,
                                 String password,
                                 String department) {
        super(id, firstName, lastName, email, password, "Tech Support Specialist", department);
        this.assignedComplaintIds = new ArrayList<>();
        this.supportLog           = new ArrayList<>();
    }

    @Override
    public String getRole() { return "TechSupport"; }

    @Override
    public void printMenu() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.printf ("║  TechSupport Portal — %-18s║%n", firstName + "  ");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  [1] Submit a Complaint                  ║");
        System.out.println("║  [2] View All Open Complaints            ║");
        System.out.println("║  [3] Resolve a Complaint                 ║");
        System.out.println("║  [4] Reject a Complaint                  ║");
        System.out.println("║  [5] View My Support Log                 ║");
        System.out.println("║  [6] Change Password                     ║");
        System.out.println("║  [9] View Profile                        ║");
        System.out.println("║  [0] Logout                              ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    @Override
    public String getSupportDepartment() { return department; }

    @Override
    public void logSupportAction(String action) {
        String entry = java.time.LocalDateTime.now() + " " + getFullName() + ": " + action;
        supportLog.add(entry);
        System.out.println("  [SUPPORT] " + entry);
    }

    public void addAssignedComplaint(String complaintId) {
        assignedComplaintIds.add(complaintId);
    }

    public void removeAssignedComplaint(String complaintId) {
        assignedComplaintIds.remove(complaintId);
    }

    public List<String> getAssignedComplaintIds() {
        return Collections.unmodifiableList(assignedComplaintIds);
    }

    public List<String> getSupportLog() {
        return Collections.unmodifiableList(supportLog);
    }
}
