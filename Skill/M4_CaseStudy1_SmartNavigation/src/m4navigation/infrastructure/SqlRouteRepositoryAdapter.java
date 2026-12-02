package m4navigation.infrastructure;

import m4navigation.domain.RoutePlan;
import m4navigation.domain.RouteRepositoryPort;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Infrastructure Adapter simulating database route storage.
 */
public final class SqlRouteRepositoryAdapter implements RouteRepositoryPort {
    private final Map<String, RoutePlan> table = new HashMap<>();

    @Override
    public void save(RoutePlan plan) {
        table.put(plan.vehicleId(), plan);
    }

    @Override
    public Optional<RoutePlan> findLatestByVehicle(String vehicleId) {
        return Optional.ofNullable(table.get(vehicleId));
    }
}
