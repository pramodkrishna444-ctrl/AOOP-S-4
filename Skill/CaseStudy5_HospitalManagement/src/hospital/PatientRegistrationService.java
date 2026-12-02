package hospital;

import java.util.Objects;

/**
 * SRP + DIP: Orchestrates patient registration by delegating validation, persistence, and event broadcasting.
 */
public final class PatientRegistrationService {
    private final PatientValidator validator;
    private final PatientRepository repository;
    private final HospitalEventBus eventBus;

    public PatientRegistrationService(PatientValidator validator,
                                      PatientRepository repository,
                                      HospitalEventBus eventBus) {
        this.validator = Objects.requireNonNull(validator);
        this.repository = Objects.requireNonNull(repository);
        this.eventBus = Objects.requireNonNull(eventBus);
    }

    public void register(Patient patient) {
        validator.validate(patient);
        if (repository.findById(patient.getPatientId()).isPresent()) {
            throw new IllegalStateException("Duplicate patient ID: " + patient.getPatientId());
        }
        repository.save(patient);
        eventBus.publish("PATIENT_REGISTERED", patient.getPatientId() + ":" + patient.getName());
    }
}
