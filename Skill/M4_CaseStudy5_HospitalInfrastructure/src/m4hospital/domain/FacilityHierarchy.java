package m4hospital.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Composite Pattern for Hospital Facilities (Campus -> Wing -> WardRoom).
 * Rich domain behaviour replaces Anaemic POJOs: rooms and wings compute capacity & maintenance readiness directly.
 */
public final class FacilityHierarchy {

    public interface FacilityComponent {
        String getName();
        int totalBeds();
        int operationalBeds();
    }

    public static final class WardRoom implements FacilityComponent {
        private final String roomCode;
        private final int beds;
        private boolean underMaintenance;

        public WardRoom(String roomCode, int beds, boolean underMaintenance) {
            if (beds <= 0) {
                throw new IllegalArgumentException("Room must have positive bed count.");
            }
            this.roomCode = roomCode;
            this.beds = beds;
            this.underMaintenance = underMaintenance;
        }

        public void markUnderMaintenance() { this.underMaintenance = true; }
        public void markOperational() { this.underMaintenance = false; }

        @Override public String getName() { return roomCode; }
        @Override public int totalBeds() { return beds; }
        @Override public int operationalBeds() { return underMaintenance ? 0 : beds; }
    }

    public static final class DepartmentWing implements FacilityComponent {
        private final String wingName;
        private final List<FacilityComponent> children = new ArrayList<>();

        public DepartmentWing(String wingName) {
            this.wingName = wingName;
        }

        public void add(FacilityComponent component) {
            children.add(component);
        }

        @Override public String getName() { return wingName; }

        @Override
        public int totalBeds() {
            return children.stream().mapToInt(FacilityComponent::totalBeds).sum();
        }

        @Override
        public int operationalBeds() {
            return children.stream().mapToInt(FacilityComponent::operationalBeds).sum();
        }
    }
}
