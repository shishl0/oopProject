package oopProject.patterns.strategy;

import oopProject.models.research.ResearchPaper;

import java.io.Serial;


public final class PlainTextFormat implements CitationFormat {

    @Serial
    private static final long serialVersionUID = 1L;

    @Override
    public String format(ResearchPaper paper) {
        return String.format(
            "%s (%d). %s. %s. [Citations: %d]",
            String.join(", ", paper.getAuthors()),
            paper.getYear(),
            paper.getTitle(),
            paper.getJournal(),
            paper.getCitationCount()
        );
    }

    @Override
    public String getFormatName() {
        return "Plain Text";
    }
}
