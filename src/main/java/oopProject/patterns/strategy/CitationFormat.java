package oopProject.patterns.strategy;

import oopProject.models.research.ResearchPaper;

import java.io.Serializable;


public interface CitationFormat extends Serializable {

    
    String format(ResearchPaper paper);

    /** Human-readable name of this format (e.g. "BibTeX", "Plain Text"). */
    String getFormatName();
}
