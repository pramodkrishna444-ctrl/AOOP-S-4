package m4navigation.domain;

import java.util.List;

/**
 * Immutable route plan computed by a {@link RoutingAlgorithm}.
 */
public record RoutePlan(String vehicleId, List<Coordinates> waypoints, double totalDistanceKm) {}
