package m4hospital.domain;

import m4hospital.validation.DomainService;
import m4hospital.validation.SingleResponsibility;

import java.util.Objects;

/**
 * Cohesive domain service obeying SRP, DIP, and @DomainService validation rules.
 */
@DomainService(maxDependencies = 2)
@SingleResponsibility(concern = "Equipment calibration verification and ward maintenance gating")
public final class FacilityMaintenanceService {
    private final EquipmentGatewayPort equipmentGateway;

    public FacilityMaintenanceService(EquipmentGatewayPort equipmentGateway) {
        this.equipmentGateway = Objects.requireNonNull(equipmentGateway);
    }

    public boolean verifyEquipmentReady(String equipmentId) {
        String status = equipmentGateway.fetchCalibrationStatus(equipmentId);
        return "CALIBRATED_OK".equals(status);
    }
}
