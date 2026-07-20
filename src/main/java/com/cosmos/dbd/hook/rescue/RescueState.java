package com.cosmos.dbd.hook.rescue;

import java.util.UUID;

/**
 * Enum representing the state of a rescue attempt.
 */
public enum RescueState {
    INITIATING("Initiating"),   // Just started
    IN_PROGRESS("In Progress"), // Being performed
    SUCCESSFUL("Successful"),   // Completed successfully
    FAILED("Failed"),           // Failed or interrupted
    CANCELED("Canceled");       // Manually canceled

    private final String displayName;

    RescueState(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isCompleted() {
        return this == SUCCESSFUL || this == FAILED || this == CANCELED;
    }
}
