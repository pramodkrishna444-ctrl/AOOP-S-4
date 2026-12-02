package m4navigation.domain;

import java.util.Optional;

/**
 * Domain Port (DIP): abstracts route persistence.
 */
public interface RouteRepositoryPort {
    void save(RoutePlan plan);
    Optional<RoutePlan> findLatestByVehicle(String vehicleId);
}
