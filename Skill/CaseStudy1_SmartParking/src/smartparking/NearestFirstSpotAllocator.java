package smartparking;

import java.util.Comparator;
import java.util.List;

/**
 * Implementation 1: Allocates the nearest eligible spot (lowest floor, then lexicographical spot ID).
 */
public final class NearestFirstSpotAllocator extends AbstractSpotAllocator {

    public NearestFirstSpotAllocator(List<ParkingSpot> initialSpots) {
        super(initialSpots);
    }

    @Override
    protected ParkingSpot selectSpot(List<ParkingSpot> eligibleSpots, Vehicle vehicle) {
        return eligibleSpots.stream()
                .min(Comparator.comparingInt(ParkingSpot::getFloor)
                        .thenComparing(ParkingSpot::getSpotId))
                .orElseThrow();
    }
}
