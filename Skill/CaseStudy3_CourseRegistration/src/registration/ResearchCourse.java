package registration;

import java.util.List;

/**
 * Supervised research course. Intentionally does NOT implement {@link Assessable} numeric exams,
 * as research courses are evaluated via faculty thesis defense rather than internal+exam splits.
 */
public final class ResearchCourse extends Course implements ResearchSupervisable {
    private final String facultyAdvisor;
    private final String researchDomain;

    public ResearchCourse(String courseCode, String title, int credits, int maxSeats,
                          List<String> prerequisites, String facultyAdvisor, String researchDomain) {
        super(courseCode, title, credits, maxSeats, prerequisites);
        this.facultyAdvisor = facultyAdvisor;
        this.researchDomain = researchDomain;
    }

    @Override
    public String getFacultyAdvisor() {
        return facultyAdvisor;
    }

    @Override
    public String getResearchDomain() {
        return researchDomain;
    }
}
