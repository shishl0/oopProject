package oopProject.models.research;

import oopProject.exceptions.SystemException;
import oopProject.patterns.strategy.CitationFormat;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;


public final class ResearchPaper implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String       title;
    private final List<String> authors;   // defensive copy — already unmodifiable
    private final String       journal;
    private final int          year;

    private int citationCount;

    
    private transient CitationFormat citationFormat;

    
    public ResearchPaper(String title,
                         List<String> authors,
                         String journal,
                         int year,
                         CitationFormat defaultFormat) {
        Objects.requireNonNull(title,   "Title must not be null");
        Objects.requireNonNull(authors, "Authors list must not be null");
        Objects.requireNonNull(journal, "Journal must not be null");
        Objects.requireNonNull(defaultFormat, "Default citation format must not be null");

        if (authors.isEmpty()) {
            throw new SystemException(
                "A research paper must have at least one author", "ERR_NO_AUTHORS");
        }
        if (year < 1900 || year > 2100) {
            throw new SystemException(
                "Implausible publication year: " + year, "ERR_INVALID_YEAR");
        }

        this.title          = title;
        this.authors        = List.copyOf(authors);  // guaranteed unmodifiable
        this.journal        = journal;
        this.year           = year;
        this.citationCount  = 0;
        this.citationFormat = defaultFormat;
    }

    
    public String cite() {
        if (citationFormat == null) {
            throw new SystemException(
                "No CitationFormat set on paper '" + title +
                "'. Call setCitationFormat() after deserialization.",
                "ERR_NO_CITATION_FORMAT");
        }
        return citationFormat.format(this);
    }

    
    public void setCitationFormat(CitationFormat format) {
        this.citationFormat = Objects.requireNonNull(format, "CitationFormat must not be null");
    }

    /** Increments the citation counter (called when another paper cites this one). */
    public void addCitation() {
        this.citationCount++;
    }

    public String       getTitle()        { return title; }
    public List<String> getAuthors()      { return authors; }  // already unmodifiable
    public String       getJournal()      { return journal; }
    public int          getYear()         { return year; }
    public int          getCitationCount(){ return citationCount; }

    
    public String getFirstAuthorLastName() {
        String[] parts = authors.get(0).trim().split("\\s+");
        return parts[parts.length - 1];
    }

    @Override
    public String toString() {
        return String.format("'%s' by %s (%d) [citations: %d]",
            title, String.join(", ", authors), year, citationCount);
    }
}
