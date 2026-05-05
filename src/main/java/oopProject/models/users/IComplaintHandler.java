package oopProject.models.users;


public interface IComplaintHandler {
    /** Returns the support department (e.g. "IT Infrastructure"). */
    String getSupportDepartment();
    /** Logs a support action for audit trail. */
    void logSupportAction(String action);
}
