package hospital;

import java.util.Objects;

/**
 * Pathology service implementing {@link DiagnosticService} and {@link SampleCollectable}.
 */
public final class BloodPanelService implements DiagnosticService, SampleCollectable {
    @Override public String getServiceCode() { return "LAB-CBC"; }
    @Override public double getFee() { return 650.0; }
    @Override public String getRequiredSampleType() { return "Venous Whole Blood (EDTA)"; }

    @Override
    public DiagnosticReport perform(Patient patient) {
        Objects.requireNonNull(patient, "patient must not be null.");
        return new DiagnosticReport(getServiceCode(), patient.getPatientId(),
                "CBC normal; sample=" + getRequiredSampleType(), getFee());
    }
}
