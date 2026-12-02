package m4elevator;

/**
 * Sealed command hierarchy for exhaustive pattern-matching switch control (Q2 & Q4).
 */
public sealed interface ElevatorAction
        permits ElevatorAction.MoveToFloor, ElevatorAction.OpenDoors,
                ElevatorAction.CloseDoors, ElevatorAction.TriggerEmergency,
                ElevatorAction.ResetFromEmergency, ElevatorAction.SetMaintenance {

    record MoveToFloor(int targetFloor) implements ElevatorAction {}
    record OpenDoors() implements ElevatorAction {}
    record CloseDoors() implements ElevatorAction {}
    record TriggerEmergency() implements ElevatorAction {}
    record ResetFromEmergency() implements ElevatorAction {}
    record SetMaintenance(boolean enable) implements ElevatorAction {}
}
