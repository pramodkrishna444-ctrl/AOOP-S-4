package m4banking;

/**
 * Explicit State Machine replacing 5 Boolean flags (which created 2^5 = 32 combinations).
 * Permits only valid transitions along the transaction lifecycle.
 */
public final class TransactionLifecycle {
    public enum State {
        INITIATED,
        AUTHORIZED,
        SETTLED,
        FAILED,
        REVERSED
    }

    private State state = State.INITIATED;

    public State getState() {
        return state;
    }

    public void authorize() {
        requireState(State.INITIATED, "authorize");
        state = State.AUTHORIZED;
    }

    public void settle() {
        requireState(State.AUTHORIZED, "settle");
        state = State.SETTLED;
    }

    public void fail() {
        if (state != State.INITIATED && state != State.AUTHORIZED) {
            throw new IllegalStateException("Cannot fail from state " + state);
        }
        state = State.FAILED;
    }

    public void reverse() {
        requireState(State.SETTLED, "reverse");
        state = State.REVERSED;
    }

    private void requireState(State expected, String action) {
        if (state != expected) {
            throw new IllegalStateException("Cannot " + action + " when in state " + state);
        }
    }
}
