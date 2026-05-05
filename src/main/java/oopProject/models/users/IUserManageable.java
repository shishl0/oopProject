package oopProject.models.users;


public interface IUserManageable {
    /** Returns the admin's clearance level (e.g. "SUPER", "REGULAR"). */
    String getAdminLevel();
    /** Audit log: records admin action locally (DB write goes through AcademicFacade). */
    void logAdminAction(String action);
}
