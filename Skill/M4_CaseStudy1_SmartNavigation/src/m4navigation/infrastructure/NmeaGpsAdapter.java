package m4navigation.infrastructure;

import m4navigation.domain.Coordinates;
import m4navigation.domain.GpsPort;

/**
 * Infrastructure Adapter translating simulated NMEA/hardware GPS telemetry into domain {@link Coordinates}.
 */
public final class NmeaGpsAdapter implements GpsPort {
    @Override
    public Coordinates currentPosition(String vehicleId) {
        // Simulates parsing an external NMEA sentence from GPS hardware.
        return new Coordinates(16.5062, 80.6480);
    }
}
