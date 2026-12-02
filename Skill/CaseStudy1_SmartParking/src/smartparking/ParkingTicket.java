package smartparking;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable allocation receipt returned to a caller upon successful parking spot allocation.
 */
public final class ParkingTicket {
    private final String ticketId;
    private final String spotId;
    private final String licensePlate;
    private final VehicleType vehicleType;
    private final ParkingZone zone;
    private final Instant issuedAt;

    public ParkingTicket(String ticketId, String spotId, String licensePlate,
                         VehicleType vehicleType, ParkingZone zone, Instant issuedAt) {
        this.ticketId = Objects.requireNonNull(ticketId, "ticketId must not be null.");
        this.spotId = Objects.requireNonNull(spotId, "spotId must not be null.");
        this.licensePlate = Objects.requireNonNull(licensePlate, "licensePlate must not be null.");
        this.vehicleType = Objects.requireNonNull(vehicleType, "vehicleType must not be null.");
        this.zone = Objects.requireNonNull(zone, "zone must not be null.");
        this.issuedAt = Objects.requireNonNull(issuedAt, "issuedAt must not be null.");
    }

    public String getTicketId() { return ticketId; }
    public String getSpotId() { return spotId; }
    public String getLicensePlate() { return licensePlate; }
    public VehicleType getVehicleType() { return vehicleType; }
    public ParkingZone getZone() { return zone; }
    public Instant getIssuedAt() { return issuedAt; }

    @Override
    public String toString() {
        return "ParkingTicket{id=" + ticketId + ", spot=" + spotId +
                ", plate=" + licensePlate + ", zone=" + zone + "}";
    }
}
