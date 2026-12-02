package hospital;

/**
 * SRP: Dedicated exclusively to validating {@link Patient} registration data.
 */
public final class PatientValidator {
    public void validate(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient must not be null.");
        }
        if (patient.getPatientId().isBlank()) {
            throw new IllegalArgumentException("Patient ID must be non-blank.");
        }
        if (patient.getName().isBlank()) {
            throw new IllegalArgumentException("Patient name must be non-blank.");
        }
        if (patient.getAge() < 0 || patient.getAge() > 130) {
            throw new IllegalArgumentException("Invalid patient age: " + patient.getAge());
        }
        if (patient.getContact().isBlank()) {
            throw new IllegalArgumentException("Patient contact must be non-blank.");
        }
    }
}
