package com.cosmos.dbd.player;

import java.util.Objects;
import java.util.UUID;

/**
 * Immutable representation of a player in a Dead by Daylight match.
 * Use PlayerManager.changeState/Health to update player state.
 */
public class DBDPlayer {

    private final UUID uuid;
    private final String name;
    private final PlayerRole role;
    private final PlayerState state;
    private final PlayerHealth health;
    private final int hookCount;              // For survivors: how many times hooked
    private final long joinedAt;              // Timestamp when player joined match
    private final long createdAt;             // Timestamp when this object was created

    /**
     * Create a new DBDPlayer.
     * Use PlayerManager to create players, not directly.
     */
    public DBDPlayer(
        UUID uuid,
        String name,
        PlayerRole role,
        PlayerState state,
        PlayerHealth health,
        int hookCount,
        long joinedAt
    ) {
        this.uuid = Objects.requireNonNull(uuid, "UUID cannot be null");
        this.name = Objects.requireNonNull(name, "Name cannot be null");
        this.role = Objects.requireNonNull(role, "Role cannot be null");
        this.state = Objects.requireNonNull(state, "State cannot be null");
        this.health = Objects.requireNonNull(health, "Health cannot be null");
        this.hookCount = Math.max(0, hookCount);
        this.joinedAt = joinedAt;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters (all immutable)

    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public PlayerRole getRole() {
        return role;
    }

    public PlayerState getState() {
        return state;
    }

    public PlayerHealth getHealth() {
        return health;
    }

    public int getHookCount() {
        return hookCount;
    }

    public long getJoinedAt() {
        return joinedAt;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    // Convenience methods

    public boolean isKiller() {
        return role.isKiller();
    }

    public boolean isSurvivor() {
        return role.isSurvivor();
    }

    public boolean isInGame() {
        return state.isAlive() || state == PlayerState.SPECTATING;
    }

    public boolean isAlive() {
        return state.isAlive();
    }

    public boolean canMove() {
        return state.canMove();
    }

    public long getSessionDuration() {
        return System.currentTimeMillis() - joinedAt;
    }

    /**
     * Create a copy of this player with updated state.
     * Used internally by PlayerManager.
     */
    public DBDPlayer withState(PlayerState newState) {
        return new DBDPlayer(
            this.uuid,
            this.name,
            this.role,
            newState,
            this.health,
            this.hookCount,
            this.joinedAt
        );
    }

    /**
     * Create a copy of this player with updated health.
     * Used internally by PlayerManager.
     */
    public DBDPlayer withHealth(PlayerHealth newHealth) {
        return new DBDPlayer(
            this.uuid,
            this.name,
            this.role,
            this.state,
            newHealth,
            this.hookCount,
            this.joinedAt
        );
    }

    /**
     * Create a copy of this player with incremented hook count.
     * Used internally by PlayerManager.
     */
    public DBDPlayer withIncrementedHookCount() {
        return new DBDPlayer(
            this.uuid,
            this.name,
            this.role,
            this.state,
            this.health,
            this.hookCount + 1,
            this.joinedAt
        );
    }

    /**
     * Create a copy of this player with a new role.
     * Used internally by PlayerManager.
     */
    public DBDPlayer withRole(PlayerRole newRole) {
        return new DBDPlayer(
            this.uuid,
            this.name,
            newRole,
            this.state,
            this.health,
            this.hookCount,
            this.joinedAt
        );
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof DBDPlayer other)) return false;
        return uuid.equals(other.uuid);
    }

    @Override
    public int hashCode() {
        return uuid.hashCode();
    }

    @Override
    public String toString() {
        return String.format(
            "DBDPlayer{uuid=%s, name=%s, role=%s, state=%s, health=%s}",
            uuid, name, role, state, health
        );
    }
}
