package hospital;

import java.util.Objects;

/**
 * Radiology service implementing {@link DiagnosticService} and {@link ImagingCapable}.
 */
public final class MriScanService implements DiagnosticService, ImagingCapable {
    @Override public String getServiceCode() { return "RAD-MRI"; }
    @Override public double getFee() { return 4500.0; }
    @Override public String getImagingModality() { return "3T Magnetic Resonance Imaging"; }

    @Override
    public DiagnosticReport perform(Patient patient) {
        Objects.requireNonNull(patient, "patient must not be null.");
        return new DiagnosticReport(getServiceCode(), patient.getPatientId(),
                "MRI scan completed via " + getImagingModality(), getFee());
    }
}
