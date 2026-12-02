package m4elevator;

import java.util.Objects;

/**
 * Explicit State Machine + Sealed-Class Switch controller for the Smart Elevator.
 */
public final class ElevatorController {
    private final int minFloor;
    private final int maxFloor;
    private final ElevatorEventBus eventBus;

    private int currentFloor = 0;
    private ElevatorState state = ElevatorState.IDLE_DOOR_CLOSED;

    public ElevatorController(int minFloor, int maxFloor, ElevatorEventBus eventBus) {
        this.minFloor = minFloor;
        this.maxFloor = maxFloor;
        this.eventBus = Objects.requireNonNull(eventBus);
    }

    public int getCurrentFloor() { return currentFloor; }
    public ElevatorState getState() { return state; }
    public int getMinFloor() { return minFloor; }
    public int getMaxFloor() { return maxFloor; }

    public void execute(ElevatorAction action) {
        switch (action) {
            case ElevatorAction.MoveToFloor(int target) -> moveTo(target);
            case ElevatorAction.OpenDoors() -> openDoors();
            case ElevatorAction.CloseDoors() -> closeDoors();
            case ElevatorAction.TriggerEmergency() -> triggerEmergency();
            case ElevatorAction.ResetFromEmergency() -> resetEmergency();
            case ElevatorAction.SetMaintenance(boolean enable) -> setMaintenance(enable);
        }
    }

    private void moveTo(int target) {
        if (target < minFloor || target > maxFloor) {
            throw new IllegalArgumentException("Floor out of bounds: " + target);
        }
        if (state != ElevatorState.IDLE_DOOR_CLOSED) {
            throw new IllegalStateException("Cannot move from state " + state);
        }
        if (target == currentFloor) {
            openDoors();
            return;
        }
        state = target > currentFloor ? ElevatorState.MOVING_UP : ElevatorState.MOVING_DOWN;
        eventBus.publish("MOVING", currentFloor, state);
        currentFloor = target;
        state = ElevatorState.IDLE_DOOR_CLOSED;
        eventBus.publish("ARRIVED", currentFloor, state);
    }

    private void openDoors() {
        if (state != ElevatorState.IDLE_DOOR_CLOSED && state != ElevatorState.IDLE_DOOR_OPEN) {
            throw new IllegalStateException("Cannot open doors in state " + state);
        }
        state = ElevatorState.IDLE_DOOR_OPEN;
        eventBus.publish("DOORS_OPENED", currentFloor, state);
    }

    private void closeDoors() {
        if (state != ElevatorState.IDLE_DOOR_OPEN && state != ElevatorState.IDLE_DOOR_CLOSED) {
            throw new IllegalStateException("Cannot close doors in state " + state);
        }
        state = ElevatorState.IDLE_DOOR_CLOSED;
        eventBus.publish("DOORS_CLOSED", currentFloor, state);
    }

    private void triggerEmergency() {
        state = ElevatorState.EMERGENCY_HALT;
        eventBus.publish("EMERGENCY_HALT", currentFloor, state);
    }

    private void resetEmergency() {
        if (state != ElevatorState.EMERGENCY_HALT) {
            throw new IllegalStateException("Not in EMERGENCY_HALT.");
        }
        state = ElevatorState.IDLE_DOOR_CLOSED;
        eventBus.publish("EMERGENCY_CLEARED", currentFloor, state);
    }

    private void setMaintenance(boolean enable) {
        if (enable) {
            if (state != ElevatorState.IDLE_DOOR_CLOSED) {
                throw new IllegalStateException("Must be IDLE_DOOR_CLOSED to enter maintenance.");
            }
            state = ElevatorState.MAINTENANCE;
            eventBus.publish("MAINTENANCE_ON", currentFloor, state);
        } else {
            if (state != ElevatorState.MAINTENANCE) {
                throw new IllegalStateException("Not in MAINTENANCE.");
            }
            state = ElevatorState.IDLE_DOOR_CLOSED;
            eventBus.publish("MAINTENANCE_OFF", currentFloor, state);
        }
    }
}
