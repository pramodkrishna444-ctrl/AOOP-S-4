package hospital;

/**
 * Observer Pattern + DIP: Domain event listener interface.
 * New departments, SMS notifications, or external FHIR integrations subscribe without modifying core services.
 */
public interface HospitalEventListener {
    void onEvent(String eventType, String payload);
}
