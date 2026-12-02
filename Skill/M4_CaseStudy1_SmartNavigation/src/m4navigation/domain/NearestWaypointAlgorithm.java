package m4navigation.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure domain implementation of nearest-neighbor waypoint ordering.
 */
public final class NearestWaypointAlgorithm implements RoutingAlgorithm {
    @Override
    public RoutePlan planRoute(String vehicleId, Coordinates origin, List<Coordinates> stops) {
        List<Coordinates> remaining = new ArrayList<>(stops);
        List<Coordinates> ordered = new ArrayList<>();
        ordered.add(origin);

        Coordinates current = origin;
        double totalKm = 0.0;
        while (!remaining.isEmpty()) {
            int bestIdx = 0;
            double bestDist = current.distanceKmTo(remaining.get(0));
            for (int i = 1; i < remaining.size(); i++) {
                double d = current.distanceKmTo(remaining.get(i));
                if (d < bestDist) {
                    bestDist = d;
                    bestIdx = i;
                }
            }
            Coordinates next = remaining.remove(bestIdx);
            ordered.add(next);
            totalKm += bestDist;
            current = next;
        }
        return new RoutePlan(vehicleId, List.copyOf(ordered), totalKm);
    }
}
