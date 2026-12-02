package m4navigation.domain;

/**
 * Domain Port (DIP): abstracts GPS hardware/provider reading.
 */
public interface GpsPort {
    Coordinates currentPosition(String vehicleId);
}
