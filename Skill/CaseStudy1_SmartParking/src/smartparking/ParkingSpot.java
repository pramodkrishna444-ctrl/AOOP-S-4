package smartparking;

import java.util.Objects;

/**
 * Represents a physical parking spot with zone restrictions and occupancy state.
 */
public final class ParkingSpot {
    private final String spotId;
    private final int floor;
    private final ParkingZone zone;
    private final VehicleType allowedType;
    private final boolean permitRequired;
    private boolean occupied;
    private String occupiedByPlate;

    public ParkingSpot(String spotId, int floor, ParkingZone zone, VehicleType allowedType, boolean permitRequired) {
        if (spotId == null || spotId.isBlank()) {
            throw new IllegalArgumentException("spotId must be non-blank.");
        }
        if (floor < 0) {
            throw new IllegalArgumentException("floor must be non-negative.");
        }
        this.spotId = spotId;
        this.floor = floor;
        this.zone = Objects.requireNonNull(zone, "zone must not be null.");
        this.allowedType = Objects.requireNonNull(allowedType, "allowedType must not be null.");
        this.permitRequired = permitRequired;
        this.occupied = false;
        this.occupiedByPlate = null;
    }

    public boolean isEligibleFor(Vehicle vehicle) {
        if (vehicle == null || occupied) {
            return false;
        }
        if (permitRequired && !vehicle.hasPermit()) {
            return false;
        }
        if (allowedType == vehicle.getType()) {
            return true;
        }
        // Standard CAR spots in GENERAL_ZONE may accommodate EVs if EV charging spots are full,
        // whereas specialized spots (VIP, ACCESSIBLE, TWO_WHEELER) enforce strict matching.
        return allowedType == VehicleType.CAR && vehicle.getType() == VehicleType.EV && zone == ParkingZone.GENERAL_ZONE;
    }

    public void occupy(String licensePlate) {
        if (occupied) {
            throw new IllegalStateException("Spot " + spotId + " is already occupied.");
        }
        this.occupied = true;
        this.occupiedByPlate = Objects.requireNonNull(licensePlate);
    }

    public void vacate() {
        if (!occupied) {
            throw new IllegalStateException("Spot " + spotId + " is already vacant.");
        }
        this.occupied = false;
        this.occupiedByPlate = null;
    }

    public String getSpotId() {
        return spotId;
    }

    public int getFloor() {
        return floor;
    }

    public ParkingZone getZone() {
        return zone;
    }

    public VehicleType getAllowedType() {
        return allowedType;
    }

    public boolean isPermitRequired() {
        return permitRequired;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public String getOccupiedByPlate() {
        return occupiedByPlate;
    }

    /**
     * Returns a defensive snapshot copy so callers cannot mutate internal spot state.
     */
    public ParkingSpot snapshot() {
        ParkingSpot copy = new ParkingSpot(spotId, floor, zone, allowedType, permitRequired);
        copy.occupied = this.occupied;
        copy.occupiedByPlate = this.occupiedByPlate;
        return copy;
    }
}
