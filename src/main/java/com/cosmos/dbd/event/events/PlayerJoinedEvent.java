package com.cosmos.dbd.event.events;

import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.player.DBDPlayer;

import java.util.Objects;

/**
 * Fired when a player joins a match.
 */
public class PlayerJoinedEvent implements GameEvent {

    public static final String TYPE = "PLAYER_JOINED";

    private final DBDPlayer player;
    private final long timestamp;

    public PlayerJoinedEvent(DBDPlayer player) {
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

    public DBDPlayer getPlayer() {
        return player;
    }
}
