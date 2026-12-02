package m4hospital.infrastructure;

import m4hospital.domain.EquipmentGatewayPort;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Gateway Integration Stack combining Adapter, Caching Proxy, and Audit Decorator.
 */
public final class EquipmentGatewayStack {

    /** Incompatible vendor SDK simulated adaptee. */
    public static final class VendorBiomedSdk {
        public int querySensorCode(String serialNo) {
            return serialNo.startsWith("MRI") ? 200 : 503;
        }
    }

    /** Adapter translating vendor integer codes into domain status strings. */
    public static final class VendorEquipmentAdapter implements EquipmentGatewayPort {
        private final VendorBiomedSdk sdk;

        public VendorEquipmentAdapter(VendorBiomedSdk sdk) {
            this.sdk = sdk;
        }

        @Override
        public String fetchCalibrationStatus(String equipmentId) {
            return sdk.querySensorCode(equipmentId) == 200 ? "CALIBRATED_OK" : "RECALIBRATION_NEEDED";
        }
    }

    /** Caching Proxy avoiding repeated hardware calls for already-queried equipment IDs. */
    public static final class CachingEquipmentProxy implements EquipmentGatewayPort {
        private final EquipmentGatewayPort realPort;
        private final Map<String, String> cache = new HashMap<>();

        public CachingEquipmentProxy(EquipmentGatewayPort realPort) {
            this.realPort = realPort;
        }

        @Override
        public String fetchCalibrationStatus(String equipmentId) {
            return cache.computeIfAbsent(equipmentId, realPort::fetchCalibrationStatus);
        }

        public int cachedCount() { return cache.size(); }
    }

    /** Audit Decorator logging every gateway check. */
    public static final class AuditEquipmentDecorator implements EquipmentGatewayPort {
        private final EquipmentGatewayPort next;
        private final List<String> auditEntries;

        public AuditEquipmentDecorator(EquipmentGatewayPort next, List<String> auditEntries) {
            this.next = next;
            this.auditEntries = auditEntries;
        }

        @Override
        public String fetchCalibrationStatus(String equipmentId) {
            String status = next.fetchCalibrationStatus(equipmentId);
            auditEntries.add(equipmentId + " -> " + status);
            return status;
        }
    }
}
