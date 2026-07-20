package com.cosmos.dbd.event.events;

import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.player.DBDPlayer;
import com.cosmos.dbd.player.PlayerRole;

import java.util.Objects;
import java.util.UUID;

/**
 * Fired when a player is assigned a role (KILLER or SURVIVOR).
 */
public class PlayerRoleAssignedEvent implements GameEvent {

    public static final String TYPE = "PLAYER_ROLE_ASSIGNED";

    private final UUID playerUuid;
    private final PlayerRole role;
    private final long timestamp;
    private final DBDPlayer player;  // Current player snapshot

    public PlayerRoleAssignedEvent(
        UUID playerUuid,
        PlayerRole role,
        DBDPlayer player
    ) {
        this.playerUuid = Objects.requireNonNull(playerUuid, "Player UUID cannot be null");
        this.role = Objects.requireNonNull(role, "Role cannot be null");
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

    public PlayerRole getRole() {
        return role;
    }

    public DBDPlayer getPlayer() {
        return player;
    }
}
