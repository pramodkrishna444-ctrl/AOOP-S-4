package registration;

import java.util.List;

/**
 * Practical laboratory course implementing both {@link Assessable} and {@link LabResourceAllocatable}.
 */
public final class LabCourse extends Course implements Assessable, LabResourceAllocatable {
    private final String labRoom;
    private final boolean safetyTrainingRequired;

    public LabCourse(String courseCode, String title, int credits, int maxSeats,
                     List<String> prerequisites, String labRoom, boolean safetyTrainingRequired) {
        super(courseCode, title, credits, maxSeats, prerequisites);
        this.labRoom = labRoom;
        this.safetyTrainingRequired = safetyTrainingRequired;
    }

    @Override
    public String getLabRoom() {
        return labRoom;
    }

    @Override
    public boolean isSafetyTrainingRequired() {
        return safetyTrainingRequired;
    }

    @Override
    public String getAssessmentBreakdown() {
        return "60% Continuous Lab Experiments + 40% Lab Practical Exam";
    }

    @Override
    public double computeWeightedScore(double internalScore, double examScore) {
        return 0.60 * internalScore + 0.40 * examScore;
    }
}
