package smartparking;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Shared skeletal implementation of {@link SpotAllocator} that enforces preconditions,
 * postconditions, class invariants, synchronization, and failure atomicity across strategies.
 */
public abstract class AbstractSpotAllocator implements SpotAllocator {
    protected final Map<String, ParkingSpot> spotsById = new LinkedHashMap<>();
    protected final Map<String, ParkingTicket> activeTicketsById = new LinkedHashMap<>();
    protected final Map<String, String> activeTicketIdByPlate = new LinkedHashMap<>();

    protected AbstractSpotAllocator(List<ParkingSpot> initialSpots) {
        if (initialSpots == null || initialSpots.isEmpty()) {
            throw new IllegalArgumentException("Allocator requires at least one parking spot.");
        }
        for (ParkingSpot spot : initialSpots) {
            Objects.requireNonNull(spot, "Spot list must not contain null.");
            if (spotsById.containsKey(spot.getSpotId())) {
                throw new IllegalArgumentException("Duplicate spotId: " + spot.getSpotId());
            }
            spotsById.put(spot.getSpotId(), spot.snapshot());
        }
    }

    @Override
    public final synchronized Optional<ParkingTicket> allocateSpot(Vehicle vehicle) {
        Objects.requireNonNull(vehicle, "Vehicle must not be null.");
        if (activeTicketIdByPlate.containsKey(vehicle.getLicensePlate())) {
            throw new IllegalStateException(
                    "Vehicle " + vehicle.getLicensePlate() + " already holds an active parking ticket.");
        }

        List<ParkingSpot> eligible = new ArrayList<>();
        for (ParkingSpot spot : spotsById.values()) {
            if (spot.isEligibleFor(vehicle)) {
                eligible.add(spot);
            }
        }

        if (eligible.isEmpty()) {
            return Optional.empty();
        }

        ParkingSpot chosen = selectSpot(eligible, vehicle);
        if (chosen == null || !chosen.isEligibleFor(vehicle)) {
            throw new IllegalStateException("Allocation strategy returned an ineligible spot.");
        }

        chosen.occupy(vehicle.getLicensePlate());
        ParkingTicket ticket = new ParkingTicket(
                "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                chosen.getSpotId(),
                vehicle.getLicensePlate(),
                vehicle.getType(),
                chosen.getZone(),
                Instant.now());
        activeTicketsById.put(ticket.getTicketId(), ticket);
        activeTicketIdByPlate.put(vehicle.getLicensePlate(), ticket.getTicketId());
        return Optional.of(ticket);
    }

    @Override
    public final synchronized void releaseSpot(ParkingTicket ticket) {
        Objects.requireNonNull(ticket, "Ticket must not be null.");
        ParkingTicket active = activeTicketsById.get(ticket.getTicketId());
        if (active == null) {
            throw new IllegalStateException("Ticket is unknown or already released: " + ticket.getTicketId());
        }
        ParkingSpot spot = spotsById.get(active.getSpotId());
        if (spot == null || !spot.isOccupied()) {
            throw new IllegalStateException("Invariant corruption: spot not occupied for active ticket.");
        }
        spot.vacate();
        activeTicketsById.remove(active.getTicketId());
        activeTicketIdByPlate.remove(active.getLicensePlate());
    }

    @Override
    public final synchronized boolean isTicketActive(String ticketId) {
        Objects.requireNonNull(ticketId, "ticketId must not be null.");
        return activeTicketsById.containsKey(ticketId);
    }

    @Override
    public final synchronized Optional<ParkingSpot> inspectSpot(String spotId) {
        if (spotId == null || spotId.isBlank()) {
            throw new IllegalArgumentException("spotId must be non-blank.");
        }
        ParkingSpot spot = spotsById.get(spotId);
        return spot == null ? Optional.empty() : Optional.of(spot.snapshot());
    }

    @Override
    public final synchronized int getTotalSpotCount() {
        return spotsById.size();
    }

    @Override
    public final synchronized int getAvailableSpotCount() {
        return spotsById.size() - activeTicketsById.size();
    }

    @Override
    public final synchronized int getOccupiedSpotCount() {
        return activeTicketsById.size();
    }

    /**
     * Strategy hook implemented by concrete allocators to choose one spot from eligible candidates.
     */
    protected abstract ParkingSpot selectSpot(List<ParkingSpot> eligibleSpots, Vehicle vehicle);
}
