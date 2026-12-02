package registration;

import java.util.List;

/**
 * Core lecture-based regular course. Closed leaf in the sealed hierarchy.
 */
public final class RegularCourse extends Course implements Assessable {
    private final boolean coreRequirement;

    public RegularCourse(String courseCode, String title, int credits, int maxSeats,
                         List<String> prerequisites, boolean coreRequirement) {
        super(courseCode, title, credits, maxSeats, prerequisites);
        this.coreRequirement = coreRequirement;
    }

    public boolean isCoreRequirement() {
        return coreRequirement;
    }

    @Override
    public String getAssessmentBreakdown() {
        return "40% Internal + 60% End-Semester Exam";
    }

    @Override
    public double computeWeightedScore(double internalScore, double examScore) {
        return 0.40 * internalScore + 0.60 * examScore;
    }
}
