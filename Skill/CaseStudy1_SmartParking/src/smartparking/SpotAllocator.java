package smartparking;

import java.util.Optional;

/**
 * Contract for the University Smart Parking Management System ({@code SpotAllocator}).
 *
 * <p><b>Class Invariants:</b>
 * <ul>
 *   <li><b>INV-1 (Conservation of Spots):</b> {@code getAvailableSpotCount() + getOccupiedSpotCount() == getTotalSpotCount()},
 *       and {@code 0 <= getAvailableSpotCount() <= getTotalSpotCount()}.</li>
 *   <li><b>INV-2 (Bijective Occupancy):</b> Every active {@link ParkingTicket} maps to a unique occupied
 *       {@link ParkingSpot}, and every occupied spot has exactly one active ticket for its recorded license plate.</li>
 *   <li><b>INV-3 (Restriction Consistency):</b> No occupied spot violates vehicle-type or permit eligibility
 *       ({@code spot.getAllowedType()} and {@code spot.isPermitRequired()}).</li>
 *   <li><b>INV-4 (Non-Negative Capacity):</b> Total spot count is strictly positive ({@code getTotalSpotCount() > 0})
 *       and spot IDs are unique and non-blank.</li>
 * </ul>
 *
 * <p><b>Six Additional Contract Clauses (Not Part of Method Signatures):</b>
 * <ol>
 *   <li><b>Clause 1 — No Double-Allocation (Mutual Exclusion):</b> A spot already occupied by an active ticket
 *       must never be assigned to a second vehicle until {@link #releaseSpot(ParkingTicket)} completes.</li>
 *   <li><b>Clause 2 — No Duplicate Vehicle Entry:</b> A vehicle with an already-active ticket (same normalized
 *       license plate) must not hold two simultaneous parking spots.</li>
 *   <li><b>Clause 3 — Failure Atomicity (Strong Exception Safety):</b> If {@code allocateSpot} or {@code releaseSpot}
 *       throws an exception or returns {@code Optional.empty()}, all spot occupancies, counts, and active tickets
 *       must remain in their exact pre-call state.</li>
 *   <li><b>Clause 4 — Defensive Copying / Snapshot Isolation:</b> Any {@link ParkingSpot} returned by
 *       {@link #inspectSpot(String)} must be an isolated snapshot; mutating it must not alter internal allocator state.</li>
 *   <li><b>Clause 5 — Non-Idempotent Strict Release:</b> Releasing the same {@link ParkingTicket} twice must fail on
 *       the second call with {@link IllegalStateException} rather than silently succeeding or corrupting counts.</li>
 *   <li><b>Clause 6 — Deterministic &amp; Thread-Safe Serialization:</b> Concurrent calls to {@code allocateSpot} and
 *       {@code releaseSpot} must serialize cleanly without race conditions, lost updates, or invariant drift.</li>
 * </ol>
 */
public interface SpotAllocator {

    /**
     * Allocates an eligible parking spot for the given vehicle.
     *
     * @param vehicle the vehicle requesting parking; must not be {@code null}, and its license plate
     *                must not currently hold an active allocation.
     * @return an {@link Optional} containing an immutable {@link ParkingTicket} if an eligible spot is available,
     *         or {@link Optional#empty()} if no eligible spot is currently free.
     *
     * <p><b>Preconditions:</b>
     * <ul>
     *   <li>{@code vehicle != null}</li>
     *   <li>Vehicle license plate does not already have an active ticket in this allocator.</li>
     * </ul>
     *
     * <p><b>Postconditions:</b>
     * <ul>
     *   <li>If return value is present ({@code ticket}):
     *     <ul>
     *       <li>{@code ticket.getLicensePlate().equals(vehicle.getLicensePlate())}</li>
     *       <li>Spot {@code ticket.getSpotId()} transitions from vacant to occupied by {@code vehicle.getLicensePlate()}</li>
     *       <li>The assigned spot satisfies {@code spot.isEligibleFor(vehicle)} before occupation</li>
     *       <li>{@code getAvailableSpotCount() == old(getAvailableSpotCount()) - 1}</li>
     *     </ul>
     *   </li>
     *   <li>If return value is empty: allocator state and {@code getAvailableSpotCount()} remain unchanged.</li>
     * </ul>
     *
     * @throws NullPointerException     if {@code vehicle} is {@code null}
     * @throws IllegalStateException    if {@code vehicle.getLicensePlate()} already has an active ticket
     */
    Optional<ParkingTicket> allocateSpot(Vehicle vehicle);

    /**
     * Releases the parking spot associated with an active {@link ParkingTicket}.
     *
     * @param ticket the active ticket issued by this allocator; must not be {@code null} and must still be active.
     *
     * <p><b>Preconditions:</b>
     * <ul>
     *   <li>{@code ticket != null}</li>
     *   <li>{@code isTicketActive(ticket.getTicketId()) == true}</li>
     * </ul>
     *
     * <p><b>Postconditions:</b>
     * <ul>
     *   <li>{@code isTicketActive(ticket.getTicketId()) == false}</li>
     *   <li>Spot {@code ticket.getSpotId()} becomes vacant and eligible for future allocations</li>
     *   <li>{@code getAvailableSpotCount() == old(getAvailableSpotCount()) + 1}</li>
     * </ul>
     *
     * @throws NullPointerException  if {@code ticket} is {@code null}
     * @throws IllegalStateException if {@code ticket} is unknown or has already been released
     */
    void releaseSpot(ParkingTicket ticket);

    /**
     * Checks whether a ticket ID currently corresponds to an active parked vehicle.
     *
     * @param ticketId non-null ticket identifier
     * @return {@code true} if active, {@code false} otherwise
     * @throws NullPointerException if {@code ticketId} is {@code null}
     */
    boolean isTicketActive(String ticketId);

    /**
     * Returns an isolated defensive snapshot of the spot with the given ID.
     *
     * @param spotId non-blank spot identifier
     * @return {@link Optional} containing a defensive copy of the spot, or empty if not found
     * @throws IllegalArgumentException if {@code spotId} is {@code null} or blank
     */
    Optional<ParkingSpot> inspectSpot(String spotId);

    /**
     * @return total number of spots managed by this allocator (always {@code > 0}).
     */
    int getTotalSpotCount();

    /**
     * @return number of currently vacant spots ({@code 0 <= result <= getTotalSpotCount()}).
     */
    int getAvailableSpotCount();

    /**
     * @return number of currently occupied spots ({@code getTotalSpotCount() - getAvailableSpotCount()}).
     */
    int getOccupiedSpotCount();
}
