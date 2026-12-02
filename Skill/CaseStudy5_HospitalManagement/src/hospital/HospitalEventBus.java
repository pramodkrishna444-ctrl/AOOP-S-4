package hospital;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Observer Subject managing event subscriptions and broadcasting domain events.
 */
public final class HospitalEventBus {
    private final List<HospitalEventListener> listeners = new ArrayList<>();

    public void subscribe(HospitalEventListener listener) {
        listeners.add(Objects.requireNonNull(listener));
    }

    public void publish(String eventType, String payload) {
        for (HospitalEventListener listener : listeners) {
            listener.onEvent(eventType, payload);
        }
    }
}
