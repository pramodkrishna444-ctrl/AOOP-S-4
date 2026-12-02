package m4elevator;

/**
 * Explicit elevator states replacing 4 Boolean flags (isMoving, isDoorOpen, isEmergency, isMaintenanceMode).
 * Eliminates impossible combinations such as moving while doors are open or moving during emergency.
 */
public enum ElevatorState {
    IDLE_DOOR_CLOSED,
    IDLE_DOOR_OPEN,
    MOVING_UP,
    MOVING_DOWN,
    EMERGENCY_HALT,
    MAINTENANCE
}
