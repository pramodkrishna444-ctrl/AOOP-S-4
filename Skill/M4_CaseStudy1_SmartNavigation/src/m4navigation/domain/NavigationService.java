package m4navigation.domain;

import java.util.List;
import java.util.Objects;

/**
 * Law of Demeter & DIP-compliant domain service.
 * Dependencies point inward to domain ports only (zero infrastructure imports).
 */
public final class NavigationService {
    private final GpsPort gpsPort;
    private final RouteRepositoryPort routeRepository;
    private final DeliveryNotificationPort notificationPort;
    private final RoutingAlgorithm routingAlgorithm;

    public NavigationService(GpsPort gpsPort,
                             RouteRepositoryPort routeRepository,
                             DeliveryNotificationPort notificationPort,
                             RoutingAlgorithm routingAlgorithm) {
        this.gpsPort = Objects.requireNonNull(gpsPort);
        this.routeRepository = Objects.requireNonNull(routeRepository);
        this.notificationPort = Objects.requireNonNull(notificationPort);
        this.routingAlgorithm = Objects.requireNonNull(routingAlgorithm);
    }

    /**
     * Law of Demeter: caller passes only vehicleId and stops; NavigationService asks its direct
     * collaborators ({@code gpsPort}, {@code routingAlgorithm}, {@code routeRepository}, {@code notificationPort})
     * rather than reaching through chained internal objects like {@code fleet.getVehicle().getGps().getFix()}.
     */
    public RoutePlan dispatchDeliveryRoute(String vehicleId, List<Coordinates> stops) {
        Coordinates current = gpsPort.currentPosition(vehicleId);
        RoutePlan plan = routingAlgorithm.planRoute(vehicleId, current, stops);
        routeRepository.save(plan);
        notificationPort.notifyArrivalEta(vehicleId, plan.totalDistanceKm());
        return plan;
    }

    public double remainingDistanceTo(String vehicleId, Coordinates destination) {
        return gpsPort.currentPosition(vehicleId).distanceKmTo(destination);
    }
}
