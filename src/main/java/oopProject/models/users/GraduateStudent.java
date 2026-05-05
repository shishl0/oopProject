package oopProject.models.users;

import oopProject.models.research.IResearcher;
import oopProject.models.research.ResearchDegree;
import oopProject.models.research.ResearchPaper;

import java.io.Serial;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;


public class GraduateStudent extends Student implements IResearcher {

    @Serial
    private static final long serialVersionUID = 1L;

    private String         dissertationTopic;
    private String         supervisorId;      // Teacher's ID
    private ResearchDegree degree;
    private final List<ResearchPaper> publications;

    public GraduateStudent(String id,
                           String firstName,
                           String lastName,
                           String email,
                           String password,
                           int year,
                           String major,
                           ResearchDegree degree) {
        super(id, firstName, lastName, email, password, year, major);
        this.degree           = Objects.requireNonNull(degree, "Degree must not be null");
        this.publications     = new ArrayList<>();
        this.dissertationTopic = "";
        this.supervisorId      = null;
    }

    @Override
    public String getRole() {
        return "GraduateStudent";
    }

    @Override
    public void printMenu() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.printf ("║  Graduate Portal — %-21s║%n", firstName + "  ");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  [1] View Transcript                     ║");
        System.out.println("║  [2] Register for a Course               ║");
        System.out.println("║  [3] Drop a Course                       ║");
        System.out.println("║  [4] Browse University Journal           ║");
        System.out.println("║  [5] Research Options                    ║");
        System.out.println("║  [6] Dissertation Info                   ║");
        System.out.println("║  [7] Change Password                     ║");
        System.out.println("║  [0] Logout                              ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    @Override
    public void publishPaper(ResearchPaper paper) {
        Objects.requireNonNull(paper, "Paper must not be null");
        publications.add(paper);
        System.out.printf("  [Research] %s published: '%s'%n", getFullName(), paper.getTitle());
    }

    @Override
    public List<ResearchPaper> getPublications() {
        return Collections.unmodifiableList(publications);
    }

    @Override
    public int calculateHIndex() {
        List<Integer> citations = publications.stream()
            .map(ResearchPaper::getCitationCount)
            .sorted(Collections.reverseOrder())
            .toList();
        int h = 0;
        for (int i = 0; i < citations.size(); i++) {
            if (citations.get(i) >= i + 1) h = i + 1;
            else break;
        }
        return h;
    }

    public void setDissertationTopic(String topic) {
        this.dissertationTopic = topic != null ? topic : "";
    }

    public void setSupervisorId(String supervisorId) {
        this.supervisorId = supervisorId;
    }

    public void printDissertationInfo() {
        System.out.println("\n  ══ Dissertation Info ════════════════════════");
        System.out.println("  Degree     : " + degree.getDisplayName());
        System.out.println("  Topic      : " + (dissertationTopic.isBlank() ? "(not set)" : dissertationTopic));
        System.out.println("  Supervisor : " + (supervisorId != null ? supervisorId : "(not assigned)"));
        System.out.println("  Papers     : " + publications.size());
        System.out.println("  H-Index    : " + calculateHIndex());
        System.out.println("  ═════════════════════════════════════════════\n");
    }

    public ResearchDegree getDegree()           { return degree; }
    public String         getDissertationTopic(){ return dissertationTopic; }
    public String         getSupervisorId()     { return supervisorId; }
}
