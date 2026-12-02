package m4elevator;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Chain of Responsibility + Command + Functional Interfaces (Predicate, Function, Consumer, Supplier)
 * for validating and dispatching elevator floor requests.
 */
public final class RequestPipeline {

    public interface RequestHandler {
        boolean handle(ElevatorController controller, int requestedFloor);
    }

    /** Builds a Chain of Responsibility combining maintenance/emergency gates, Predicate validation, and dispatch. */
    public static RequestHandler buildChain(
            Predicate<Integer> validFloorPredicate,
            Function<Integer, Integer> etaSecondsCalculator,
            Consumer<String> statusConsumer,
            Supplier<String> fallbackBannerSupplier) {

        RequestHandler dispatchStep = (ctrl, floor) -> {
            int eta = etaSecondsCalculator.apply(Math.abs(floor - ctrl.getCurrentFloor()));
            ctrl.execute(new ElevatorAction.MoveToFloor(floor));
            statusConsumer.accept("Dispatched to floor " + floor + " (ETA " + eta + "s)");
            return true;
        };

        RequestHandler floorGate = (ctrl, floor) -> {
            if (!validFloorPredicate.test(floor)) {
                statusConsumer.accept(fallbackBannerSupplier.get() + ": invalid floor " + floor);
                return false;
            }
            return dispatchStep.handle(ctrl, floor);
        };

        // Outermost gate: rejects floor requests in EMERGENCY_HALT or MAINTENANCE
        return (ctrl, floor) -> {
            if (ctrl.getState() == ElevatorState.EMERGENCY_HALT || ctrl.getState() == ElevatorState.MAINTENANCE) {
                statusConsumer.accept(fallbackBannerSupplier.get() + ": blocked in state " + ctrl.getState());
                return false;
            }
            return floorGate.handle(ctrl, floor);
        };
    }
}
