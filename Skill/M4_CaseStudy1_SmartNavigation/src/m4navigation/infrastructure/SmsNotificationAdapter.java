package m4navigation.infrastructure;

import m4navigation.domain.DeliveryNotificationPort;

/**
 * Infrastructure Adapter simulating external SMS gateway notification.
 */
public final class SmsNotificationAdapter implements DeliveryNotificationPort {
    @Override
    public void notifyArrivalEta(String vehicleId, double remainingDistanceKm) {
        System.out.printf("[SMS-GATEWAY] Vehicle %s route distance: %.2f km%n", vehicleId, remainingDistanceKm);
    }
}
