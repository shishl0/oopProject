package oopProject.models.research;

import java.util.List;


public interface IResearcher {

    
    void publishPaper(ResearchPaper paper);

    
    int calculateHIndex();

    /**
     * Returns an unmodifiable view of all published papers.
     */
    List<ResearchPaper> getPublications();
}
