package registration;

/**
 * Segregated role interface specific to laboratory courses requiring equipment/safety checks.
 */
public interface LabResourceAllocatable {
    String getLabRoom();
    boolean isSafetyTrainingRequired();
}
