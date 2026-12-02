package hospital;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * OCP-compliant Factory Pattern: new diagnostic services register via {@link #register}
 * without editing conditional {@code if/else} chains.
 */
public final class DiagnosticServiceFactory {
    private final Map<String, Supplier<DiagnosticService>> registry = new HashMap<>();

    public void register(String serviceCode, Supplier<DiagnosticService> supplier) {
        registry.put(Objects.requireNonNull(serviceCode), Objects.requireNonNull(supplier));
    }

    public DiagnosticService create(String serviceCode) {
        Supplier<DiagnosticService> supplier = registry.get(serviceCode);
        if (supplier == null) {
            throw new IllegalArgumentException("Unknown diagnostic service code: " + serviceCode);
        }
        return supplier.get();
    }
}
