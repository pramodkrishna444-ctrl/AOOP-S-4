package hospital;

/**
 * LSP & ISP root contract for diagnostic/medical services.
 * Every subtype guarantees a non-null {@link DiagnosticReport} with positive fee and non-blank findings.
 */
public interface DiagnosticService {
    String getServiceCode();
    double getFee();
    DiagnosticReport perform(Patient patient);
}
