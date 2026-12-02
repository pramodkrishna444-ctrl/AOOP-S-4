package m4hospital;

import m4hospital.domain.EquipmentGatewayPort;
import m4hospital.domain.FacilityHierarchy;
import m4hospital.domain.FacilityMaintenanceService;
import m4hospital.infrastructure.EquipmentGatewayStack;
import m4hospital.validation.ArchitectureDesignValidator;

import java.util.ArrayList;
import java.util.List;

/**
 * Runs Composite facility checks, Gateway Integration Stack (Adapter + Caching Proxy + Audit Decorator),
 * characterization invariants, and the Reflection ArchitectureDesignValidator.
 */
public final class HospitalRefactorTest {
    public static void main(String[] args) {
        // 1. Composite Facility Hierarchy:
        var icu = new FacilityHierarchy.DepartmentWing("ICU Wing");
        var r1 = new FacilityHierarchy.WardRoom("ICU-101", 4, false);
        var r2 = new FacilityHierarchy.WardRoom("ICU-102", 2, true);
        icu.add(r1);
        icu.add(r2);
        if (icu.totalBeds() != 6 || icu.operationalBeds() != 4) {
            throw new AssertionError("Composite operational bed count failed.");
        }

        // 2. Gateway Stack (Audit Decorator -> Caching Proxy -> Vendor Adapter):
        List<String> audit = new ArrayList<>();
        var proxy = new EquipmentGatewayStack.CachingEquipmentProxy(
                new EquipmentGatewayStack.VendorEquipmentAdapter(
                        new EquipmentGatewayStack.VendorBiomedSdk()));
        EquipmentGatewayPort stack = new EquipmentGatewayStack.AuditEquipmentDecorator(proxy, audit);

        var service = new FacilityMaintenanceService(stack);
        if (!service.verifyEquipmentReady("MRI-01") || !service.verifyEquipmentReady("MRI-01")) {
            throw new AssertionError("Expected MRI-01 calibrated.");
        }
        if (service.verifyEquipmentReady("XRAY-02")) {
            throw new AssertionError("Expected XRAY-02 needing recalibration.");
        }
        if (proxy.cachedCount() != 2 || audit.size() != 3) {
            throw new AssertionError("Expected 2 cached entries and 3 audit logs.");
        }

        // 3. Reflection design validation:
        ArchitectureDesignValidator.main(args);
        System.out.println("[PASS] M4 Case Study 5: Composite, Gateway Stack, and Reflection Validation passed!");
    }
}
