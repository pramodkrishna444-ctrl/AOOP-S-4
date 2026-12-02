package hospital;

/**
 * Immutable diagnostic output produced by any {@link DiagnosticService}.
 */
public record DiagnosticReport(String serviceCode, String patientId, String findings, double fee) {}
