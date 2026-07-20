package com.cosmos.dbd.event.events;

import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.player.DBDPlayer;
import com.cosmos.dbd.player.PlayerHealth;

import java.util.Objects;
import java.util.UUID;

/**
 * Fired when a player's health changes (HEALTHY -> INJURED -> DYING).
 */
public class PlayerHealthChangedEvent implements GameEvent {

    public static final String TYPE = "PLAYER_HEALTH_CHANGED";

    private final UUID playerUuid;
    private final PlayerHealth oldHealth;
    private final PlayerHealth newHealth;
    private final long timestamp;
    private final DBDPlayer player;  // Current player snapshot

    public PlayerHealthChangedEvent(
        UUID playerUuid,
        PlayerHealth oldHealth,
        PlayerHealth newHealth,
        DBDPlayer player
    ) {
        this.playerUuid = Objects.requireNonNull(playerUuid, "Player UUID cannot be null");
        this.oldHealth = Objects.requireNonNull(oldHealth, "Old health cannot be null");
        this.newHealth = Objects.requireNonNull(newHealth, "New health cannot be null");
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

    public PlayerHealth getOldHealth() {
        return oldHealth;
    }

    public PlayerHealth getNewHealth() {
        return newHealth;
    }

    public DBDPlayer getPlayer() {
        return player;
    }
}
