package com.cosmos.dbd.event.events;

import com.cosmos.dbd.event.GameEvent;

import java.util.Objects;

/**
 * Fired when a player dies (on hook or other cause).
 */
public class PlayerDeadEvent implements GameEvent {

    public static final String TYPE = "PLAYER_DEAD";

    private final java.util.UUID playerUuid;
    private final String cause;  // "hook", "collapse", etc.
    private final long timestamp;

    public PlayerDeadEvent(java.util.UUID playerUuid, String cause) {
        this.playerUuid = Objects.requireNonNull(playerUuid, "PlayerUuid cannot be null");
        this.cause = Objects.requireNonNull(cause, "Cause cannot be null");
        this.timestamp = System.currentTimeMillis();
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public long getTimestamp() {
        return timestamp;
    }

    public java.util.UUID getPlayerUuid() {
        return playerUuid;
    }

    public String getCause() {
        return cause;
    }
}
