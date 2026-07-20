package com.cosmos.dbd.game;

/**
 * Enum representing the current game phase.
 * Defines the progression: LOBBY → COUNTDOWN → PLAYING → ENDGAME → FINISHED
 */
public enum GamePhase {
    LOBBY("Lobby", "§7"),           // Waiting for players
    COUNTDOWN("Countdown", "§6"),   // About to start
    PLAYING("Playing", "§a"),       // Active gameplay
    ENDGAME("Endgame", "§c"),       // Collapse/escape phase
    FINISHED("Finished", "§8");     // Match complete

    private final String displayName;
    private final String color;

    GamePhase(String displayName, String color) {
        this.displayName = displayName;
        this.color = color;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getColor() {
        return color;
    }

    public String getColoredName() {
        return color + displayName + "§r";
    }

    public boolean isGameActive() {
        return this == PLAYING || this == ENDGAME;
    }

    public boolean isGameOver() {
        return this == FINISHED;
    }
}
