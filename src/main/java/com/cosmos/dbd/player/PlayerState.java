package com.cosmos.dbd.player;

/**
 * Enum representing the current state of a player during a match.
 */
public enum PlayerState {
    ALIVE("Alive", true),           // Normal gameplay, player is active
    HOOKED("Hooked", true),         // On a hook, being hunted
    DYING("Dying", false),          // On ground, bleeding out
    DEAD("Dead", false),            // Eliminated from match
    ESCAPED("Escaped", false),      // Successfully escaped
    SPECTATING("Spectating", false); // Watching after death

    private final String displayName;
    private final boolean canMove; // Can player move around?

    PlayerState(String displayName, boolean canMove) {
        this.displayName = displayName;
        this.canMove = canMove;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean canMove() {
        return canMove;
    }

    public boolean isAlive() {
        return this == ALIVE || this == HOOKED;
    }

    public boolean isGameOver() {
        return this == DEAD || this == ESCAPED;
    }

    public boolean isSpectating() {
        return this == SPECTATING;
    }
}
