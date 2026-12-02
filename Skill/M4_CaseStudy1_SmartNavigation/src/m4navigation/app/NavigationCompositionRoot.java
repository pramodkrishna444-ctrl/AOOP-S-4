package m4navigation.app;

import m4navigation.domain.Coordinates;
import m4navigation.domain.NavigationService;
import m4navigation.domain.NearestWaypointAlgorithm;
import m4navigation.domain.RoutePlan;
import m4navigation.infrastructure.NmeaGpsAdapter;
import m4navigation.infrastructure.SmsNotificationAdapter;
import m4navigation.infrastructure.SqlRouteRepositoryAdapter;

import java.util.List;

/**
 * Composition Root: the single place where concrete infrastructure adapters are wired
 * into pure domain services.
 */
public final class NavigationCompositionRoot {
    public static NavigationService createProductionService() {
        return new NavigationService(
                new NmeaGpsAdapter(),
                new SqlRouteRepositoryAdapter(),
                new SmsNotificationAdapter(),
                new NearestWaypointAlgorithm());
    }

    public static void main(String[] args) {
        NavigationService service = createProductionService();
        RoutePlan plan = service.dispatchDeliveryRoute("TRUCK-09", List.of(
                new Coordinates(16.5150, 80.6320),
                new Coordinates(16.4980, 80.6600)));
        System.out.printf("[COMPOSITION-ROOT] Planned %d waypoints, total %.2f km%n",
                plan.waypoints().size(), plan.totalDistanceKm());
    }
}
