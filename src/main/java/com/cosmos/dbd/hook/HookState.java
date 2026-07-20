package com.cosmos.dbd.hook;

/**
 * Enum representing the state of a hook.
 */
public enum HookState {
    EMPTY("Empty"),      // No survivor on it
    OCCUPIED("Occupied"); // Survivor hooked

    private final String displayName;

    HookState(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isEmpty() {
        return this == EMPTY;
    }
}
