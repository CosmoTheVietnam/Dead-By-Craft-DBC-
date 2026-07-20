package com.cosmos.dbd.event.events;

import com.cosmos.dbd.event.GameEvent;

import java.util.Objects;

/**
 * Fired when a player is unhooked.
 */
public class PlayerUnhookedEvent implements GameEvent {

    public static final String TYPE = "PLAYER_UNHOOKED";

    private final java.util.UUID playerUuid;
    private final int hookId;
    private final long timestamp;

    public PlayerUnhookedEvent(java.util.UUID playerUuid, int hookId) {
        this.playerUuid = Objects.requireNonNull(playerUuid, "PlayerUuid cannot be null");
        this.hookId = hookId;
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

    public int getHookId() {
        return hookId;
    }
}
