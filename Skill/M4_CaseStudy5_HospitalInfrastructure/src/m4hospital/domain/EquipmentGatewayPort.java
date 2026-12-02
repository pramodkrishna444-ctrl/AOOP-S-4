package m4hospital.domain;

/**
 * Domain Port for external laboratory/equipment diagnostics (protected by Adapter + Proxy + Decorator).
 */
public interface EquipmentGatewayPort {
    String fetchCalibrationStatus(String equipmentId);
}
