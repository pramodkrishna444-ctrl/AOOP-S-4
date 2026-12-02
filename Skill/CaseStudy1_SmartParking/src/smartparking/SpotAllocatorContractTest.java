package smartparking;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * Common Contract-Testing Suite for {@link SpotAllocator}.
 * Evaluates all implementations solely through the {@link SpotAllocator} interface,
 * and verifies that {@link SaboteurSpotAllocator} is caught on every contract breach.
 */
public final class SpotAllocatorContractTest {

    public static void main(String[] args) {
        List<Function<List<ParkingSpot>, SpotAllocator>> validImplementations = List.of(
                NearestFirstSpotAllocator::new,
                ZonePrioritySpotAllocator::new,
                LoadBalancedFloorAllocator::new);

        String[] names = {
                "NearestFirstSpotAllocator",
                "ZonePrioritySpotAllocator",
                "LoadBalancedFloorAllocator"
        };

        for (int i = 0; i < validImplementations.size(); i++) {
            runAllContractTests(names[i], validImplementations.get(i), true);
        }

        System.out.println("\n--- Running SaboteurSpotAllocator against Contract Suite ---");
        runAllContractTests("SaboteurSpotAllocator", SaboteurSpotAllocator::new, false);
    }

    private static List<ParkingSpot> sampleLot() {
        return List.of(
                new ParkingSpot("F0-TW-1", 0, ParkingZone.TWO_WHEELER_ZONE, VehicleType.TWO_WHEELER, false),
                new ParkingSpot("F0-GEN-1", 0, ParkingZone.GENERAL_ZONE, VehicleType.CAR, false),
                new ParkingSpot("F0-VIP-1", 0, ParkingZone.VIP_ZONE, VehicleType.VIP, true),
                new ParkingSpot("F1-EV-1", 1, ParkingZone.EV_CHARGING_ZONE, VehicleType.EV, false),
                new ParkingSpot("F1-GEN-2", 1, ParkingZone.GENERAL_ZONE, VehicleType.CAR, false)
        );
    }

    private static void runAllContractTests(
            String implName,
            Function<List<ParkingSpot>, SpotAllocator> factory,
            boolean expectAllPass) {
        int passed = 0;
        int failed = 0;
        List<String> failures = new ArrayList<>();

        List<Runnable> checks = List.of(
                () -> testPreconditionNullVehicleThrows(factory.apply(sampleLot())),
                () -> testRestrictionAndPermitEnforcement(factory.apply(sampleLot())),
                () -> testNoDoubleAllocationAndConservationInvariant(factory.apply(sampleLot())),
                () -> testDuplicateActivePlateRejectedWithFailureAtomicity(factory.apply(sampleLot())),
                () -> testReleaseAndDoubleReleaseRejected(factory.apply(sampleLot())),
                () -> testDefensiveSnapshotIsolation(factory.apply(sampleLot()))
        );

        String[] checkNames = {
                "Precondition: null vehicle throws NullPointerException",
                "Postcondition/INV-3: vehicle & permit restrictions enforced",
                "Clause 1 & INV-1: no double-allocation & spot conservation",
                "Clause 2 & Clause 3: duplicate plate rejected with failure atomicity",
                "Clause 5 & Postcondition: release works once, double-release throws",
                "Clause 4: inspectSpot returns isolated defensive snapshot"
        };

        for (int i = 0; i < checks.size(); i++) {
            try {
                checks.get(i).run();
                passed++;
            } catch (AssertionError | RuntimeException ex) {
                failed++;
                failures.add("  [CAUGHT] " + checkNames[i] + " -> " + ex.getMessage());
            }
        }

        System.out.printf("[%s] Passed: %d/%d, Failed: %d%n", implName, passed, checks.size(), failed);
        for (String f : failures) {
            System.out.println(f);
        }

        if (expectAllPass && failed > 0) {
            throw new AssertionError(implName + " failed contract tests unexpectedly!");
        }
        if (!expectAllPass && failed == 0) {
            throw new AssertionError("Saboteur was NOT caught by contract suite!");
        }
    }

    private static void testPreconditionNullVehicleThrows(SpotAllocator allocator) {
        try {
            allocator.allocateSpot(null);
            throw new AssertionError("Expected NullPointerException for null vehicle.");
        } catch (NullPointerException expected) {
            assertTrue(allocator.getAvailableSpotCount() == allocator.getTotalSpotCount(),
                    "State mutated after null-vehicle rejection.");
        }
    }

    private static void testRestrictionAndPermitEnforcement(SpotAllocator allocator) {
        Vehicle vipNoPermit = new Vehicle("VIP001", VehicleType.VIP, false);
        Optional<ParkingTicket> denied = allocator.allocateSpot(vipNoPermit);
        assertTrue(denied.isEmpty(), "VIP without permit must not be allocated a VIP permit-required spot.");

        Vehicle vipWithPermit = new Vehicle("VIP002", VehicleType.VIP, true);
        ParkingTicket granted = allocator.allocateSpot(vipWithPermit)
                .orElseThrow(() -> new AssertionError("VIP with permit should receive VIP spot."));
        assertTrue(granted.getZone() == ParkingZone.VIP_ZONE,
                "VIP vehicle assigned wrong zone: " + granted.getZone());
    }

    private static void testNoDoubleAllocationAndConservationInvariant(SpotAllocator allocator) {
        int total = allocator.getTotalSpotCount();
        Vehicle car1 = new Vehicle("AP01AA1111", VehicleType.CAR, false);
        Vehicle car2 = new Vehicle("AP01BB2222", VehicleType.CAR, false);
        Vehicle car3 = new Vehicle("AP01CC3333", VehicleType.CAR, false);

        ParkingTicket t1 = allocator.allocateSpot(car1).orElseThrow();
        ParkingTicket t2 = allocator.allocateSpot(car2).orElseThrow();
        assertTrue(!t1.getSpotId().equals(t2.getSpotId()),
                "Double-allocated same spot " + t1.getSpotId() + " to two cars!");
        assertTrue(allocator.getAvailableSpotCount() + allocator.getOccupiedSpotCount() == total,
                "Conservation invariant INV-1 broken.");

        // Only 2 CAR spots exist in sampleLot; a 3rd CAR must receive Optional.empty().
        Optional<ParkingTicket> t3 = allocator.allocateSpot(car3);
        assertTrue(t3.isEmpty(), "Allocated non-CAR spot to 3rd CAR when CAR spots are full.");
    }

    private static void testDuplicateActivePlateRejectedWithFailureAtomicity(SpotAllocator allocator) {
        Vehicle car1 = new Vehicle("TS09XY9999", VehicleType.CAR, false);
        allocator.allocateSpot(car1).orElseThrow();
        int beforeAvail = allocator.getAvailableSpotCount();

        try {
            allocator.allocateSpot(new Vehicle("TS09XY9999", VehicleType.CAR, false));
            throw new AssertionError("Duplicate active license plate was not rejected.");
        } catch (IllegalStateException expected) {
            assertTrue(allocator.getAvailableSpotCount() == beforeAvail,
                    "Failure atomicity violated: available count changed on failed call.");
        }
    }

    private static void testReleaseAndDoubleReleaseRejected(SpotAllocator allocator) {
        int total = allocator.getTotalSpotCount();
        ParkingTicket ticket = allocator.allocateSpot(new Vehicle("KA01MN1234", VehicleType.TWO_WHEELER, false))
                .orElseThrow();
        assertTrue(allocator.isTicketActive(ticket.getTicketId()), "Ticket should be active after allocation.");
        allocator.releaseSpot(ticket);
        assertTrue(!allocator.isTicketActive(ticket.getTicketId()), "Ticket should be inactive after release.");
        assertTrue(allocator.getAvailableSpotCount() == total, "Available count not restored after release.");

        try {
            allocator.releaseSpot(ticket);
            throw new AssertionError("Double-release did not throw IllegalStateException.");
        } catch (IllegalStateException expected) {
            assertTrue(allocator.getAvailableSpotCount() == total,
                    "Available count corrupted after duplicate release.");
        }
    }

    private static void testDefensiveSnapshotIsolation(SpotAllocator allocator) {
        ParkingSpot snapshot = allocator.inspectSpot("F0-GEN-1").orElseThrow();
        snapshot.occupy("HACKED-PLATE");
        ParkingSpot reRead = allocator.inspectSpot("F0-GEN-1").orElseThrow();
        assertTrue(!reRead.isOccupied(), "External mutation of inspected ParkingSpot leaked into internal state.");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
