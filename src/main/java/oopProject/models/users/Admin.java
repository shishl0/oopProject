package oopProject.models.users;

import java.io.Serial;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class Admin extends User implements IUserManageable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** "SUPER" = can manage other Admins; "REGULAR" = normal admin scope. */
    private final String adminLevel;

    /** Local audit trail — persisted as part of this object. */
    private final List<String> auditLog;

    public Admin(String id,
                 String firstName,
                 String lastName,
                 String email,
                 String password,
                 String adminLevel) {
        super(id, firstName, lastName, email, password);
        this.adminLevel = (adminLevel == null || adminLevel.isBlank()) ? "REGULAR" : adminLevel.toUpperCase();
        this.auditLog   = new ArrayList<>();
    }

    @Override
    public String getRole() { return "Admin"; }

    @Override
    public void printMenu() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.printf ("║  Admin Portal — %-24s║%n", firstName + " [" + adminLevel + "]  ");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  [1] List All Users                      ║");
        System.out.println("║  [2] Reset User Password                 ║");
        System.out.println("║  [3] Deactivate / Restore User           ║");
        System.out.println("║  [4] View System Audit Log               ║");
        System.out.println("║  [5] Publish Journal Announcement        ║");
        System.out.println("║  [6] Change My Password                  ║");
        System.out.println("║  [9] View Profile                        ║");
        System.out.println("║  [0] Logout                              ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    @Override
    public String getAdminLevel() { return adminLevel; }

    @Override
    public void logAdminAction(String action) {
        String entry = java.time.LocalDateTime.now()
            + " [" + adminLevel + "] " + getFullName() + ": " + action;
        auditLog.add(entry);
        System.out.println("  [AUDIT] " + entry);
    }

    public List<String> getAuditLog() {
        return Collections.unmodifiableList(auditLog);
    }
}
