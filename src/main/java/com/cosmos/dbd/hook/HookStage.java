package com.cosmos.dbd.hook;

import java.util.Objects;

/**
 * Enum representing the current stage of a hook.
 */
public enum HookStage {
    FIRST("First Stage", 60, false),   // Slow bleed
    SECOND("Second Stage", 60, false), // Faster bleed
    THIRD("Third Stage", 0, true);     // Instant death

    private final String displayName;
    private final long durationSeconds;  // How long on this stage
    private final boolean instantDeath;  // Does this stage kill?

    HookStage(String displayName, long durationSeconds, boolean instantDeath) {
        this.displayName = displayName;
        this.durationSeconds = durationSeconds;
        this.instantDeath = instantDeath;
    }

    public String getDisplayName() {
        return displayName;
    }

    public long getDurationSeconds() {
        return durationSeconds;
    }

    public long getDurationMs() {
        return durationSeconds * 1000;
    }

    public boolean isInstantDeath() {
        return instantDeath;
    }

    /**
     * Get the next stage.
     */
    public HookStage getNextStage() {
        if (this == FIRST) return SECOND;
        if (this == SECOND) return THIRD;
        return THIRD;  // Already at death
    }
}
