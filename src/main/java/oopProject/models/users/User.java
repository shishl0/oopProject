package oopProject.models.users;

import oopProject.exceptions.SystemException;
import oopProject.patterns.observer.IObserver;
import oopProject.utils.HashUtils;
import oopProject.utils.Validator;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;


public abstract class User implements Serializable, IObserver {

    @Serial
    private static final long serialVersionUID = 1L;

    // Protected fields: accessible to subclasses in models.users package
    // and child classes in models.academic / models.research via inheritance.
    // Subclasses can read these but are encouraged to use the provided getters
    // so future-proofing validation can be added here.
    /** Unique identifier — format: YY + RoleCode(2) + 6 digits */
    protected final String id;

    /** Legal first name */
    protected String firstName;

    /** Legal last name */
    protected String lastName;

    /** Institutional email address */
    protected String email;

    // Private fields: encapsulated completely — no direct subclass access.
    // All mutation goes through the methods below, which contain the rules.
    /** SHA-256 hash of the user's password — NEVER stored or exposed as plain text */
    private String passwordHash;

    
    private boolean isActive;

    /** Timestamp of account creation — immutable after construction */
    private final LocalDateTime createdAt;

    /** Timestamp of the last successful login */
    private LocalDateTime lastLoginAt;

    // Constructor — Fail-Fast validation
    
    protected User(String id,
                   String firstName,
                   String lastName,
                   String email,
                   String password) {

        // Fail-Fast: validate before any assignment
        if (!Validator.isValidId(id)) {
            throw new SystemException(
                "Invalid user ID format: '" + id + "'. Expected YY+2UpperCaseLetters+6Digits",
                "ERR_INVALID_ID"
            );
        }
        if (!Validator.isNotBlank(firstName)) {
            throw new SystemException("First name must not be blank", "ERR_BLANK_FIRSTNAME");
        }
        if (!Validator.isNotBlank(lastName)) {
            throw new SystemException("Last name must not be blank", "ERR_BLANK_LASTNAME");
        }
        if (!Validator.isNotBlank(email)) {
            throw new SystemException("Email must not be blank", "ERR_BLANK_EMAIL");
        }
        if (!Validator.isNotBlank(password)) {
            throw new SystemException("Password must not be blank", "ERR_BLANK_PASSWORD");
        }

        // Assign only after all checks pass
        this.id           = id;
        this.firstName    = firstName;
        this.lastName     = lastName;
        this.email        = email;
        this.passwordHash = HashUtils.sha256(password);  // hash immediately
        this.isActive     = true;
        this.createdAt    = LocalDateTime.now();
        this.lastLoginAt  = null;
    }

    // Abstract contract — every concrete role MUST implement these
    
    public abstract String getRole();

    
    public abstract void printMenu();

    /**
     * Prints the user's profile information.
     */
    public void viewProfile() {
        System.out.println("\n  ── User Profile ────────────────────────────────");
        System.out.println("  ID        : " + id);
        System.out.println("  Name      : " + getFullName());
        System.out.println("  Email     : " + email);
        System.out.println("  Role      : " + getRole());
        System.out.println("  Status    : " + (isActive ? "Active" : "Inactive"));
        System.out.println("  Joined    : " + oopProject.utils.TimeManager.getInstance().format(createdAt));
        System.out.println("  Last login: " + (lastLoginAt != null ? oopProject.utils.TimeManager.getInstance().format(lastLoginAt) : "Never"));
        System.out.println("  ────────────────────────────────────────────────\n");
    }

    // Password management — private logic, public interface
    
    public boolean checkPassword(String candidatePassword) {
        return HashUtils.verify(candidatePassword, this.passwordHash);
    }

    
    public void changePassword(String oldPassword, String newPassword) {
        if (!checkPassword(oldPassword)) {
            throw new SystemException("Incorrect current password", "ERR_WRONG_PASSWORD");
        }
        if (!Validator.isNotBlank(newPassword)) {
            throw new SystemException("New password must not be blank", "ERR_BLANK_PASSWORD");
        }
        this.passwordHash = HashUtils.sha256(newPassword);
    }

    // Soft-delete — controlled exclusively here
    
    public void deactivate() {
        this.isActive = false;
    }

    /**
     * Reactivates a previously deactivated account.
     */
    public void reactivate() {
        this.isActive = true;
    }

    
    public void forceSetPassword(String newPassword) {
        if (!Validator.isNotBlank(newPassword)) {
            throw new SystemException("New password must not be blank", "ERR_BLANK_PASSWORD");
        }
        this.passwordHash = HashUtils.sha256(newPassword);
    }

    
    public void recordLogin() {
        this.lastLoginAt = LocalDateTime.now();
    }

    
    @Override
    public void update(String message) {
        System.out.printf("  🔔 [%s] %s%n", getFullName(), message);
    }

    // Public getters — stable query API
    public String getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    /** Convenience: "FirstName LastName" */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getEmail() {
        return email;
    }

    public void updateInfo(String firstName, String lastName, String email) {
        if (firstName != null && !firstName.isBlank()) this.firstName = firstName;
        if (lastName != null && !lastName.isBlank()) this.lastName = lastName;
        if (email != null && !email.isBlank()) this.email = email;
    }

    public boolean isActive() {
        return isActive;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }

    // Object identity — based solely on the immutable ID
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s %s (id=%s, active=%b)",
            getRole(), firstName, lastName, id, isActive);
    }
}
