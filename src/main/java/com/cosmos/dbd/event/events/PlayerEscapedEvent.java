package com.cosmos.dbd.event.events;

import com.cosmos.dbd.event.GameEvent;

import java.util.Objects;

/**
 * Fired when a player escapes (exits the map).
 */
public class PlayerEscapedEvent implements GameEvent {

    public static final String TYPE = "PLAYER_ESCAPED";

    private final java.util.UUID playerUuid;
    private final long timestamp;

    public PlayerEscapedEvent(java.util.UUID playerUuid) {
        this.playerUuid = Objects.requireNonNull(playerUuid, "PlayerUuid cannot be null");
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
}
