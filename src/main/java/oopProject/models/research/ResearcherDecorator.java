package oopProject.models.research;

import oopProject.models.users.User;

import java.io.Serial;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;


public class ResearcherDecorator extends User implements IResearcher {

    @Serial
    private static final long serialVersionUID = 1L;

    /** The user being decorated — all User-state operations delegate here. */
    private final User wrappedUser;

    /** Researcher-specific state — owned exclusively by the decorator. */
    private final List<ResearchPaper> publications;

    
    public ResearcherDecorator(User wrappedUser) {
        super(
            wrappedUser.getId(),
            wrappedUser.getFirstName(),
            wrappedUser.getLastName(),
            wrappedUser.getEmail(),
            // Unique-per-user dummy so SHA-256 of this shell is never reused across users.
            "DEC_SHELL_" + wrappedUser.getId()
        );
        this.wrappedUser  = Objects.requireNonNull(wrappedUser, "wrappedUser must not be null");
        this.publications = new ArrayList<>();
    }

    // This ensures the decorator is a fully transparent pass-through for
    // every User operation, and state changes persist on the real object.

    @Override
    public boolean checkPassword(String candidate) {
        return wrappedUser.checkPassword(candidate);
    }

    @Override
    public void changePassword(String oldPassword, String newPassword) {
        wrappedUser.changePassword(oldPassword, newPassword);
    }

    @Override
    public void deactivate() {
        wrappedUser.deactivate();
        super.deactivate();    // keep the shell in sync for safety
    }

    @Override
    public void reactivate() {
        wrappedUser.reactivate();
        super.reactivate();
    }

    
    @Override
    public boolean isActive() {
        return wrappedUser.isActive();
    }

    @Override
    public void recordLogin() {
        wrappedUser.recordLogin();
        super.recordLogin();
    }

    @Override
    public String getRole() {
        return wrappedUser.getRole() + " + Researcher";
    }

    @Override
    public void printMenu() {
        wrappedUser.printMenu();
        System.out.println("  ──── Researcher Extensions ────────────────");
        System.out.println("  [R1] Publish Research Paper");
        System.out.println("  [R2] View All Publications");
        System.out.println("  [R3] Calculate H-Index");
        System.out.println("  ────────────────────────────────────────────");
    }

    @Override
    public void publishPaper(ResearchPaper paper) {
        Objects.requireNonNull(paper, "Paper must not be null");
        publications.add(paper);
        System.out.printf("[Researcher] %s published: %s%n",
            wrappedUser.getFullName(), paper);
    }

    
    @Override
    public int calculateHIndex() {
        List<Integer> sorted = publications.stream()
            .map(ResearchPaper::getCitationCount)
            .sorted(Collections.reverseOrder())
            .toList();

        int h = 0;
        for (int i = 0; i < sorted.size(); i++) {
            if (sorted.get(i) >= i + 1) {
                h = i + 1;
            } else {
                break;
            }
        }
        return h;
    }

    @Override
    public List<ResearchPaper> getPublications() {
        return Collections.unmodifiableList(publications);
    }

    
    public User getWrappedUser() {
        return wrappedUser;
    }

    @Override
    public String toString() {
        return String.format("[ResearcherDecorator wrapping %s | publications=%d | h-index=%d]",
            wrappedUser, publications.size(), calculateHIndex());
    }
}
