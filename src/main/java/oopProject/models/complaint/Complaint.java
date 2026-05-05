package oopProject.models.complaint;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.UUID;


public final class Complaint implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final String        id;
    private final String        authorId;
    private final String        description;
    private final LocalDateTime createdAt;

    private ComplaintStatus status;
    private String          resolvedBy;    // tech-support user ID
    private String          resolution;   // free-text resolution note

    public Complaint(String authorId, String description) {
        Objects.requireNonNull(authorId,    "Author ID must not be null");
        Objects.requireNonNull(description, "Description must not be null");
        if (description.isBlank()) {
            throw new IllegalArgumentException("Complaint description must not be blank");
        }
        this.id          = "CMP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.authorId    = authorId;
        this.description = description;
        this.createdAt   = LocalDateTime.now();
        this.status      = ComplaintStatus.OPEN;
    }

    public void assign(String techId) {
        if (status != ComplaintStatus.OPEN) {
            throw new IllegalStateException("Only OPEN complaints can be assigned");
        }
        this.resolvedBy = techId;
        this.status     = ComplaintStatus.IN_PROGRESS;
    }

    public void resolve(String techId, String resolutionNote) {
        this.resolvedBy = techId;
        this.resolution = resolutionNote;
        this.status     = ComplaintStatus.RESOLVED;
    }

    public void reject(String techId, String reason) {
        this.resolvedBy = techId;
        this.resolution = reason;
        this.status     = ComplaintStatus.REJECTED;
    }

    public String          getId()          { return id; }
    public String          getAuthorId()    { return authorId; }
    public String          getDescription() { return description; }
    public LocalDateTime   getCreatedAt()   { return createdAt; }
    public ComplaintStatus getStatus()      { return status; }
    public String          getResolvedBy()  { return resolvedBy != null ? resolvedBy : "—"; }
    public String          getResolution()  { return resolution != null ? resolution : "—"; }

    @Override
    public String toString() {
        return String.format("[%s] %s | Author: %s | Status: %s | Created: %s",
            id, description, authorId, status, createdAt.format(FMT));
    }
}
