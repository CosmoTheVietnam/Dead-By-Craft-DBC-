package com.cosmos.dbd.player;

/**
 * Enum representing a player's health status.
 * Survivors have three states; Killer is always HEALTHY.
 */
public enum PlayerHealth {
    HEALTHY("Healthy", 1.0f, true, true),      // Full speed, can work
    INJURED("Injured", 0.85f, false, true),    // Slower, can't work on gens
    DYING("Dying", 0.0f, false, false);        // On ground, bleeding out

    private final String displayName;
    private final float speedMultiplier;
    private final boolean canRepair;           // Can repair generators
    private final boolean canHeal;             // Can be healed by others

    PlayerHealth(String displayName, float speedMultiplier, boolean canRepair, boolean canHeal) {
        this.displayName = displayName;
        this.speedMultiplier = speedMultiplier;
        this.canRepair = canRepair;
        this.canHeal = canHeal;
    }

    public String getDisplayName() {
        return displayName;
    }

    public float getSpeedMultiplier() {
        return speedMultiplier;
    }

    public boolean canRepair() {
        return canRepair;
    }

    public boolean canHeal() {
        return canHeal;
    }

    public boolean isHealthy() {
        return this == HEALTHY;
    }

    public boolean isInjured() {
        return this == INJURED;
    }

    public boolean isDying() {
        return this == DYING;
    }
}
