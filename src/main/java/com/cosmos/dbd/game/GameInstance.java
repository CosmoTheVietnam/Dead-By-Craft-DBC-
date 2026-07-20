package com.cosmos.dbd.game;

import com.cosmos.dbd.player.DBDPlayer;
import com.cosmos.dbd.player.PlayerRole;

import java.util.*;

/**
 * Represents a single match instance.
 * Contains all game data: players, progress, timing.
 */
public class GameInstance {

    private final UUID id;
    private final long createdAt;
    private long startedAt;
    private long endedAt;
    private final List<DBDPlayer> players;
    private final Map<String, Object> metadata;  // Extensible data storage

    public GameInstance() {
        this.id = UUID.randomUUID();
        this.createdAt = System.currentTimeMillis();
        this.startedAt = 0;
        this.endedAt = 0;
        this.players = new ArrayList<>();
        this.metadata = new HashMap<>();
    }

    // Getters

    public UUID getId() {
        return id;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getStartedAt() {
        return startedAt;
    }

    public long getEndedAt() {
        return endedAt;
    }

    public List<DBDPlayer> getPlayers() {
        return new ArrayList<>(players);
    }

    public Map<String, Object> getMetadata() {
        return new HashMap<>(metadata);
    }

    // State methods

    public void start() {
        this.startedAt = System.currentTimeMillis();
    }

    public void end() {
        this.endedAt = System.currentTimeMillis();
    }

    public boolean isActive() {
        return startedAt > 0 && endedAt == 0;
    }

    public long getDuration() {
        if (startedAt == 0) {
            return 0;
        }
        long end = endedAt > 0 ? endedAt : System.currentTimeMillis();
        return end - startedAt;
    }

    // Player management

    public void addPlayer(DBDPlayer player) {
        if (player != null && !players.contains(player)) {
            players.add(player);
        }
    }

    public void removePlayer(DBDPlayer player) {
        players.remove(player);
    }

    public void removePlayer(UUID playerUuid) {
        players.removeIf(p -> p.getUuid().equals(playerUuid));
    }

    public DBDPlayer getPlayer(UUID playerUuid) {
        return players.stream()
            .filter(p -> p.getUuid().equals(playerUuid))
            .findFirst()
            .orElse(null);
    }

    public List<DBDPlayer> getSurvivors() {
        List<DBDPlayer> survivors = new ArrayList<>();
        for (DBDPlayer player : players) {
            if (player.getRole() == PlayerRole.SURVIVOR) {
                survivors.add(player);
            }
        }
        return survivors;
    }

    public DBDPlayer getKiller() {
        return players.stream()
            .filter(p -> p.getRole() == PlayerRole.KILLER)
            .findFirst()
            .orElse(null);
    }

    public int getPlayerCount() {
        return players.size();
    }

    public int getSurvivorCount() {
        return (int) players.stream()
            .filter(p -> p.getRole() == PlayerRole.SURVIVOR)
            .count();
    }

    public boolean hasKiller() {
        return getKiller() != null;
    }

    // Metadata methods

    public void setMetadata(String key, Object value) {
        metadata.put(key, value);
    }

    public Object getMetadata(String key) {
        return metadata.get(key);
    }

    public Object getMetadata(String key, Object defaultValue) {
        return metadata.getOrDefault(key, defaultValue);
    }

    @Override
    public String toString() {
        return String.format(
            "GameInstance{id=%s, players=%d, active=%s, duration=%dms}",
            id, players.size(), isActive(), getDuration()
        );
    }
}
