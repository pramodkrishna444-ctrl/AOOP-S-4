package hospital;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory implementation of {@link PatientRepository} for fast unit testing and local execution.
 */
public final class InMemoryPatientRepository implements PatientRepository {
    private final Map<String, Patient> store = new HashMap<>();

    @Override
    public void save(Patient patient) {
        store.put(patient.getPatientId(), patient);
    }

    @Override
    public Optional<Patient> findById(String patientId) {
        return Optional.ofNullable(store.get(patientId));
    }
}
