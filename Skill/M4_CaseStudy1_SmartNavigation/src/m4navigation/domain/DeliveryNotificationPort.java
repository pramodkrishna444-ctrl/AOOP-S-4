package m4navigation.domain;

/**
 * Domain Port (DIP): abstracts delivery notifications.
 */
public interface DeliveryNotificationPort {
    void notifyArrivalEta(String vehicleId, double remainingDistanceKm);
}
