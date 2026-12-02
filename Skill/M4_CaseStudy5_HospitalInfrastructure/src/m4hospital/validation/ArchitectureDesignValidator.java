package m4hospital.validation;

import m4hospital.domain.FacilityMaintenanceService;
import m4hospital.infrastructure.EquipmentGatewayStack;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Reflection-based architectural design rule validator (Case Study 5 Question 4).
 * Fails the build/test suite if a {@link DomainService} lacks {@link SingleResponsibility},
 * exceeds its dependency budget, or depends directly on infrastructure classes.
 */
public final class ArchitectureDesignValidator {

    /** Deliberately non-compliant service used to prove the validator catches violations. */
    @DomainService(maxDependencies = 2)
    static final class ViolatingGodService {
        @SuppressWarnings("unused")
        private EquipmentGatewayStack.VendorBiomedSdk directInfraSdk; // Forbidden infrastructure dependency!
        @SuppressWarnings("unused") private String dep2;
        @SuppressWarnings("unused") private String dep3; // Exceeds maxDependencies = 2!
    }

    public static List<String> validate(Class<?> clazz) {
        List<String> violations = new ArrayList<>();
        DomainService ds = clazz.getAnnotation(DomainService.class);
        if (ds == null) {
            return violations;
        }

        SingleResponsibility sr = clazz.getAnnotation(SingleResponsibility.class);
        if (sr == null || sr.concern().isBlank()) {
            violations.add(clazz.getSimpleName() + ": missing non-blank @SingleResponsibility annotation.");
        }

        Field[] fields = clazz.getDeclaredFields();
        if (fields.length > ds.maxDependencies()) {
            violations.add(clazz.getSimpleName() + ": has " + fields.length
                    + " fields/dependencies, exceeding maxDependencies=" + ds.maxDependencies());
        }

        for (Field f : fields) {
            String typeName = f.getType().getName();
            if (typeName.contains(".infrastructure.") || typeName.startsWith("java.sql.")) {
                violations.add(clazz.getSimpleName() + ": depends directly on infrastructure type " + typeName);
            }
        }
        return violations;
    }

    public static void main(String[] args) {
        List<String> validResult = validate(FacilityMaintenanceService.class);
        if (!validResult.isEmpty()) {
            throw new AssertionError("FacilityMaintenanceService failed architecture check: " + validResult);
        }
        System.out.println("[PASS] Reflection validator approved FacilityMaintenanceService.");

        List<String> badResult = validate(ViolatingGodService.class);
        if (badResult.size() != 3) {
            throw new AssertionError("Expected 3 architectural violations on ViolatingGodService, got: " + badResult);
        }
        System.out.println("[PASS] Reflection validator caught 3 design violations on ViolatingGodService:");
        badResult.forEach(v -> System.out.println("  - " + v));
    }
}
