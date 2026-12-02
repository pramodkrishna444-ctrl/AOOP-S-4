package smartparking;

import java.util.Comparator;
import java.util.List;

/**
 * Implementation 2: Prioritizes exact-match specialized zones (e.g. EV in EV_CHARGING_ZONE)
 * before falling back to general eligible spots.
 */
public final class ZonePrioritySpotAllocator extends AbstractSpotAllocator {

    public ZonePrioritySpotAllocator(List<ParkingSpot> initialSpots) {
        super(initialSpots);
    }

    @Override
    protected ParkingSpot selectSpot(List<ParkingSpot> eligibleSpots, Vehicle vehicle) {
        return eligibleSpots.stream()
                .min(Comparator
                        .comparingInt((ParkingSpot spot) -> zoneRank(spot, vehicle))
                        .thenComparingInt(ParkingSpot::getFloor)
                        .thenComparing(ParkingSpot::getSpotId))
                .orElseThrow();
    }

    private int zoneRank(ParkingSpot spot, Vehicle vehicle) {
        // Prefer exact VehicleType match over fallback (such as EV using a GENERAL_ZONE CAR spot).
        return spot.getAllowedType() == vehicle.getType() ? 0 : 1;
    }
}
