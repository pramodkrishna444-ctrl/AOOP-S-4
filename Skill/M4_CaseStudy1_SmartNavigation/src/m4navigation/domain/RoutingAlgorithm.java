package m4navigation.domain;

import java.util.List;

/**
 * Domain Strategy Port: interchangeable waypoint routing algorithm.
 */
public interface RoutingAlgorithm {
    RoutePlan planRoute(String vehicleId, Coordinates origin, List<Coordinates> stops);
}
