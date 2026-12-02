package m4navigation.domain;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Delete-the-Infrastructure Test: lives purely inside {@code m4navigation.domain} with ZERO
 * imports of {@code m4navigation.infrastructure}, proving domain logic compiles and runs even if
 * all GPS hardware and database adapters are deleted.
 */
public final class DeleteInfrastructureTest {
    public static void main(String[] args) {
        Map<String, RoutePlan> inMemoryRoutes = new HashMap<>();
        List<String> notifications = new ArrayList<>();

        GpsPort fakeGps = id -> new Coordinates(17.3850, 78.4867);
        RouteRepositoryPort fakeRepo = new RouteRepositoryPort() {
            @Override public void save(RoutePlan plan) { inMemoryRoutes.put(plan.vehicleId(), plan); }
            @Override public Optional<RoutePlan> findLatestByVehicle(String id) { return Optional.ofNullable(inMemoryRoutes.get(id)); }
        };
        DeliveryNotificationPort fakeNotify = (id, dist) -> notifications.add(id + ":" + dist);

        NavigationService domainOnly = new NavigationService(
                fakeGps, fakeRepo, fakeNotify, new NearestWaypointAlgorithm());

        RoutePlan plan = domainOnly.dispatchDeliveryRoute("VAN-42", List.of(
                new Coordinates(17.4401, 78.3489),
                new Coordinates(17.4126, 78.4482)));

        if (plan.waypoints().size() != 3 || plan.totalDistanceKm() <= 0) {
            throw new AssertionError("Domain route plan invalid.");
        }
        if (fakeRepo.findLatestByVehicle("VAN-42").isEmpty() || notifications.size() != 1) {
            throw new AssertionError("Domain port interactions failed.");
        }
        System.out.printf("[PASS] Delete-the-Infrastructure test succeeded (distance=%.2f km, zero infra deps).%n",
                plan.totalDistanceKm());
    }
}
