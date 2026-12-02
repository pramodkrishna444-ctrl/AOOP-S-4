package registration;

import java.util.List;

/**
 * Open or department elective course; marked {@code non-sealed} to illustrate controlled extensibility
 * for specialized elective tracks if needed in future semesters.
 */
public non-sealed class ElectiveCourse extends Course implements Assessable {
    private final String specializationTrack;

    public ElectiveCourse(String courseCode, String title, int credits, int maxSeats,
                          List<String> prerequisites, String specializationTrack) {
        super(courseCode, title, credits, maxSeats, prerequisites);
        this.specializationTrack = specializationTrack;
    }

    public String getSpecializationTrack() {
        return specializationTrack;
    }

    @Override
    public String getAssessmentBreakdown() {
        return "50% Project/Seminar + 50% Final Exam";
    }

    @Override
    public double computeWeightedScore(double internalScore, double examScore) {
        return 0.50 * internalScore + 0.50 * examScore;
    }
}
