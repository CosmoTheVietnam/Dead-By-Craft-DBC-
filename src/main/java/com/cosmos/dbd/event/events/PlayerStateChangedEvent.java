package com.cosmos.dbd.event.events;

import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.player.DBDPlayer;
import com.cosmos.dbd.player.PlayerState;

import java.util.Objects;
import java.util.UUID;

/**
 * Fired when a player's state changes (ALIVE -> HOOKED, etc.).
 */
public class PlayerStateChangedEvent implements GameEvent {

    public static final String TYPE = "PLAYER_STATE_CHANGED";

    private final UUID playerUuid;
    private final PlayerState oldState;
    private final PlayerState newState;
    private final long timestamp;
    private final DBDPlayer player;  // Current player snapshot

    public PlayerStateChangedEvent(
        UUID playerUuid,
        PlayerState oldState,
        PlayerState newState,
        DBDPlayer player
    ) {
        this.playerUuid = Objects.requireNonNull(playerUuid, "Player UUID cannot be null");
        this.oldState = Objects.requireNonNull(oldState, "Old state cannot be null");
        this.newState = Objects.requireNonNull(newState, "New state cannot be null");
        this.player = Objects.requireNonNull(player, "Player cannot be null");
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

    public UUID getPlayerUuid() {
        return playerUuid;
    }

    public PlayerState getOldState() {
        return oldState;
    }

    public PlayerState getNewState() {
        return newState;
    }

    public DBDPlayer getPlayer() {
        return player;
    }
}
