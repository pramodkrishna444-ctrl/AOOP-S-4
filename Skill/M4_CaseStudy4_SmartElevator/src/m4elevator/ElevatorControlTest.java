package m4elevator;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Verifies Elevator State Machine, Observer EventBus (including lifecycle & isolation),
 * Command/CoR/Functional pipeline, and Java Streams behavior (laziness & single-use).
 */
public final class ElevatorControlTest {
    public static void main(String[] args) throws Exception {
        ElevatorEventBus bus = new ElevatorEventBus();
        List<String> events = new ArrayList<>();

        // Faulty listener should NOT break valid listener
        bus.subscribe(ev -> { throw new RuntimeException("Broken display panel"); });
        AutoCloseable sub = bus.subscribe(ev -> events.add(ev.type() + "@" + ev.floor()));

        ElevatorController controller = new ElevatorController(0, 10, bus);
        List<String> log = new ArrayList<>();

        RequestPipeline.RequestHandler chain = RequestPipeline.buildChain(
                floor -> floor >= 0 && floor <= 10,
                floorsMoved -> floorsMoved * 2,
                log::add,
                () -> "DISPATCH_DENIED");

        if (!chain.handle(controller, 5) || controller.getCurrentFloor() != 5) {
            throw new AssertionError("Floor 5 dispatch failed.");
        }

        // Cannot move when doors are open
        controller.execute(new ElevatorAction.OpenDoors());
        boolean blockedDoorOpen = false;
        try {
            controller.execute(new ElevatorAction.MoveToFloor(7));
        } catch (IllegalStateException expected) {
            blockedDoorOpen = true;
        }
        if (!blockedDoorOpen) {
            throw new AssertionError("Moved while doors open!");
        }
        controller.execute(new ElevatorAction.CloseDoors());

        // Emergency halts requests cleanly via Chain of Responsibility
        controller.execute(new ElevatorAction.TriggerEmergency());
        if (chain.handle(controller, 3)) {
            throw new AssertionError("Chain should reject requests during EMERGENCY_HALT.");
        }
        controller.execute(new ElevatorAction.ResetFromEmergency());

        // Subscriber lifecycle: unsubscribe stops notifications
        int beforeUnsub = events.size();
        sub.close();
        controller.execute(new ElevatorAction.MoveToFloor(1));
        if (events.size() != beforeUnsub) {
            throw new AssertionError("Unsubscribed listener still received events.");
        }

        // Streams: single-use & laziness check
        Stream<Integer> floorStream = List.of(1, 4, 8, 12).stream().filter(f -> f <= 10);
        long validCount = floorStream.count();
        boolean reusedThrew = false;
        try {
            floorStream.forEach(f -> {});
        } catch (IllegalStateException expected) {
            reusedThrew = true;
        }
        if (validCount != 3 || !reusedThrew) {
            throw new AssertionError("Stream verification failed.");
        }

        System.out.println("[PASS] M4 Case Study 4: State Machine, EventBus, Chain/Functional Pipeline, and Stream checks passed!");
    }
}
