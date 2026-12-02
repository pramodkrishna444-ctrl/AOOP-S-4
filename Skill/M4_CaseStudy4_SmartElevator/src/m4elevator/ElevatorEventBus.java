package m4elevator;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Observer-based event bus addressing event ownership (immutable record),
 * delivery isolation (one failing subscriber does not break others),
 * ordering (FIFO dispatch), and lifecycle (explicit unsubscribe).
 */
public final class ElevatorEventBus {
    public record ElevatorEvent(String type, int floor, ElevatorState state, Instant timestamp) {}

    public interface ElevatorListener {
        void onElevatorEvent(ElevatorEvent event);
    }

    private final List<ElevatorListener> listeners = new CopyOnWriteArrayList<>();

    public AutoCloseable subscribe(ElevatorListener listener) {
        listeners.add(listener);
        return () -> listeners.remove(listener);
    }

    public void publish(String type, int floor, ElevatorState state) {
        ElevatorEvent event = new ElevatorEvent(type, floor, state, Instant.now());
        for (ElevatorListener listener : listeners) {
            try {
                listener.onElevatorEvent(event);
            } catch (RuntimeException ex) {
                // Delivery isolation: log/absorb subscriber exception so critical safety listeners still run.
            }
        }
    }
}
