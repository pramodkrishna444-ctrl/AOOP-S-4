package smartparking;

import java.util.Objects;

/**
 * Immutable value object representing a vehicle requesting a parking spot.
 */
public final class Vehicle {
    private final String licensePlate;
    private final VehicleType type;
    private final boolean hasPermit;

    public Vehicle(String licensePlate, VehicleType type, boolean hasPermit) {
        if (licensePlate == null || licensePlate.isBlank()) {
            throw new IllegalArgumentException("License plate must be non-null and non-blank.");
        }
        this.licensePlate = licensePlate.trim().toUpperCase();
        this.type = Objects.requireNonNull(type, "VehicleType must not be null.");
        this.hasPermit = hasPermit;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public VehicleType getType() {
        return type;
    }

    public boolean hasPermit() {
        return hasPermit;
    }

    @Override
    public String toString() {
        return licensePlate + " (" + type + ", permit=" + hasPermit + ")";
    }
}
