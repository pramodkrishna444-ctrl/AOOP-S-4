package hospital;

import java.util.Optional;

/**
 * DIP abstraction for patient persistence; decouples business services from storage mechanisms.
 */
public interface PatientRepository {
    void save(Patient patient);
    Optional<Patient> findById(String patientId);
}
