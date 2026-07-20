package com.cosmos.dbd.player;

/**
 * Enum representing the role a player can have in a match.
 */
public enum PlayerRole {
    KILLER("Killer", "§c"),      // Red - single player
    SURVIVOR("Survivor", "§b");  // Cyan - up to 4 players

    private final String displayName;
    private final String color;

    PlayerRole(String displayName, String color) {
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

    public boolean isKiller() {
        return this == KILLER;
    }

    public boolean isSurvivor() {
        return this == SURVIVOR;
    }
}
