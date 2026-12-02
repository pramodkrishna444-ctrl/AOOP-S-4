package hospital;

import java.util.Objects;

/**
 * Core patient domain model.
 */
public final class Patient {
    private final String patientId;
    private final String name;
    private final int age;
    private final String contact;

    public Patient(String patientId, String name, int age, String contact) {
        this.patientId = Objects.requireNonNull(patientId, "patientId must not be null.");
        this.name = Objects.requireNonNull(name, "name must not be null.");
        this.age = age;
        this.contact = Objects.requireNonNull(contact, "contact must not be null.");
    }

    public String getPatientId() { return patientId; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getContact() { return contact; }
}
