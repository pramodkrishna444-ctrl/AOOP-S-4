package registration;

/**
 * Role interface for courses evaluated with numeric/graded assessments.
 */
public interface Assessable {
    String getAssessmentBreakdown();
    double computeWeightedScore(double internalScore, double examScore);
}
