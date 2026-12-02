package smartparking;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementation 3: Balances vehicle distribution across floors by selecting an eligible spot
 * on the floor with the lowest current occupancy count.
 */
public final class LoadBalancedFloorAllocator extends AbstractSpotAllocator {

    public LoadBalancedFloorAllocator(List<ParkingSpot> initialSpots) {
        super(initialSpots);
    }

    @Override
    protected ParkingSpot selectSpot(List<ParkingSpot> eligibleSpots, Vehicle vehicle) {
        Map<Integer, Long> occupiedPerFloor = new HashMap<>();
        for (ParkingSpot spot : spotsById.values()) {
            if (spot.isOccupied()) {
                occupiedPerFloor.merge(spot.getFloor(), 1L, Long::sum);
            }
        }
        return eligibleSpots.stream()
                .min(Comparator
                        .comparingLong((ParkingSpot s) -> occupiedPerFloor.getOrDefault(s.getFloor(), 0L))
                        .thenComparingInt(ParkingSpot::getFloor)
                        .thenComparing(ParkingSpot::getSpotId))
                .orElseThrow();
    }
}
