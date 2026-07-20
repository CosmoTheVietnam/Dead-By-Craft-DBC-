package com.cosmos.dbd.generator;

/**
 * Enum representing the current state of a generator.
 */
public enum GeneratorState {
    IDLE("Idle"),                  // Not being repaired
    REPAIRING("Repairing"),        // Someone is repairing it
    BLOCKED("Blocked"),            // Killer blocked it
    REPAIRED("Repaired");          // Fully repaired

    private final String displayName;

    GeneratorState(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isActive() {
        return this == REPAIRING || this == IDLE;
    }
}
