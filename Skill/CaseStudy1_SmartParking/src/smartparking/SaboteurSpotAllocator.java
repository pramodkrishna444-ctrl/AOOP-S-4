package smartparking;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Intentionally defective ("saboteur") implementation of {@link SpotAllocator}
 * used to prove that {@link SpotAllocatorContractTest} catches contract violations:
 * <ol>
 *   <li>Ignores vehicle-type / permit restrictions when assigning spots.</li>
 *   <li>Allows double-allocation of already-occupied spots.</li>
 *   <li>Fails to reject double-release of the same ticket (silently mutates counts).</li>
 *   <li>Returns internal mutable {@link ParkingSpot} reference instead of a defensive snapshot.</li>
 * </ol>
 */
public final class SaboteurSpotAllocator implements SpotAllocator {
    private final Map<String, ParkingSpot> spots = new LinkedHashMap<>();
    private final Map<String, ParkingTicket> tickets = new LinkedHashMap<>();
    private int availableCount;

    public SaboteurSpotAllocator(List<ParkingSpot> initialSpots) {
        for (ParkingSpot s : initialSpots) {
            spots.put(s.getSpotId(), s.snapshot());
        }
        this.availableCount = spots.size();
    }

    @Override
    public Optional<ParkingTicket> allocateSpot(Vehicle vehicle) {
        if (vehicle == null) {
            throw new NullPointerException("Vehicle must not be null.");
        }
        // BUG 1 & 2: Picks first spot regardless of eligibility or occupancy!
        List<ParkingSpot> all = new ArrayList<>(spots.values());
        if (all.isEmpty()) {
            return Optional.empty();
        }
        ParkingSpot picked = all.get(0);
        // Does not check isEligibleFor or isOccupied, and does not check duplicate plate!
        if (!picked.isOccupied()) {
            picked.occupy(vehicle.getLicensePlate());
        }
        availableCount--; // Corrupts availableCount even when double-allocating!
        ParkingTicket t = new ParkingTicket(
                "SAB-" + UUID.randomUUID().toString().substring(0, 6),
                picked.getSpotId(),
                vehicle.getLicensePlate(),
                vehicle.getType(),
                picked.getZone(),
                Instant.now());
        tickets.put(t.getTicketId(), t);
        return Optional.of(t);
    }

    @Override
    public void releaseSpot(ParkingTicket ticket) {
        // BUG 3: Allows double-release without throwing IllegalStateException!
        tickets.remove(ticket.getTicketId());
        ParkingSpot spot = spots.get(ticket.getSpotId());
        if (spot != null && spot.isOccupied()) {
            spot.vacate();
        }
        availableCount++; // Increments even on duplicate release!
    }

    @Override
    public boolean isTicketActive(String ticketId) {
        return tickets.containsKey(ticketId);
    }

    @Override
    public Optional<ParkingSpot> inspectSpot(String spotId) {
        // BUG 4: Leaks internal mutable ParkingSpot instance directly!
        return Optional.ofNullable(spots.get(spotId));
    }

    @Override
    public int getTotalSpotCount() {
        return spots.size();
    }

    @Override
    public int getAvailableSpotCount() {
        return availableCount;
    }

    @Override
    public int getOccupiedSpotCount() {
        return spots.size() - availableCount;
    }
}
