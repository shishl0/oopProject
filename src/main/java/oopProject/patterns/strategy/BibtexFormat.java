package oopProject.patterns.strategy;

import oopProject.models.research.ResearchPaper;

import java.io.Serial;


public final class BibtexFormat implements CitationFormat {

    @Serial
    private static final long serialVersionUID = 1L;

    @Override
    public String format(ResearchPaper paper) {
        // BibTeX key: firstAuthorLastName + year (lowercase, spaces removed)
        String key = paper.getFirstAuthorLastName()
            .toLowerCase()
            .replaceAll("\\s+", "")
            + paper.getYear();

        return String.format(
            "@article{%s,%n" +
            "  author    = {%s},%n" +
            "  title     = {%s},%n" +
            "  journal   = {%s},%n" +
            "  year      = {%d},%n" +
            "  citations = {%d}%n" +
            "}",
            key,
            String.join(" and ", paper.getAuthors()),
            paper.getTitle(),
            paper.getJournal(),
            paper.getYear(),
            paper.getCitationCount()
        );
    }

    @Override
    public String getFormatName() {
        return "BibTeX";
    }
}
