package oopProject.models.research;


public enum ResearchDegree {
    MASTER("Master's Degree"),
    PHD("Doctor of Philosophy (PhD)");

    private final String displayName;

    ResearchDegree(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }

    @Override
    public String toString() { return displayName; }
}
