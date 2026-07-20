package com.cosmos.dbd.player;

import com.cosmos.dbd.core.Component;
import com.cosmos.dbd.core.Manager;
import com.cosmos.dbd.event.EventBus;
import com.cosmos.dbd.event.EventPriority;
import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.event.events.*;
import com.cosmos.dbd.util.logger.GameLogger;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Manages all players in the game.
 * Tracks player state, roles, health, and publishes player-related events.
 */
public class PlayerManager extends Component implements Manager {

    private final Map<UUID, DBDPlayer> players;
    private final EventBus eventBus;
    private boolean initialized;

    public PlayerManager(EventBus eventBus) {
        this.eventBus = eventBus;
        this.players = new ConcurrentHashMap<>();
        this.initialized = false;
    }

    @Override
    public void initialize() throws Exception {
        try {
            players.clear();
            eventBus.subscribe(this, EventPriority.HIGH);
            initialized = true;
            logger.info("PlayerManager initialized successfully");
        } catch (Exception e) {
            logger.error("Failed to initialize PlayerManager: %s", e.getMessage());
            throw e;
        }
    }

    @Override
    public void shutdown() {
        eventBus.unsubscribe(this);
        players.clear();
        initialized = false;
        logger.info("PlayerManager shutdown");
    }

    @Override
    public boolean isInitialized() {
        return initialized;
    }

    @Override
    public String[] getSubscribedEvents() {
        return new String[] {
            PlayerJoinedEvent.TYPE,
            PlayerLeftEvent.TYPE,
            PlayerStateChangedEvent.TYPE,
            PlayerRoleAssignedEvent.TYPE,
            PlayerHealthChangedEvent.TYPE
        };
    }

    @Override
    public void onEvent(GameEvent event) {
        // Listen to our own events for logging/monitoring
        if (event.getType().equals(PlayerStateChangedEvent.TYPE)) {
            PlayerStateChangedEvent e = (PlayerStateChangedEvent) event;
            logger.debug("Player %s state changed: %s -> %s",
                e.getPlayerUuid(),
                e.getOldState(),
                e.getNewState());
        }
    }

    /**
     * Register a new player joining the match.
     */
    public void registerPlayer(Player bukkitPlayer) {
        if (bukkitPlayer == null) {
            logger.warn("Attempted to register null player");
            return;
        }

        UUID uuid = bukkitPlayer.getUniqueId();
        if (players.containsKey(uuid)) {
            logger.warn("Player %s already registered", bukkitPlayer.getName());
            return;
        }

        // Create new DBDPlayer with initial state
        DBDPlayer player = new DBDPlayer(
            uuid,
            bukkitPlayer.getName(),
            PlayerRole.SURVIVOR,        // Default role (will be assigned later)
            PlayerState.ALIVE,          // Initial state
            PlayerHealth.HEALTHY,       // Initial health
            0,                          // No hooks yet
            System.currentTimeMillis()  // Join time
        );

        players.put(uuid, player);
        eventBus.publish(new PlayerJoinedEvent(player), EventPriority.HIGH);

        logger.info("Player %s registered (UUID: %s)", bukkitPlayer.getName(), uuid);
    }

    /**
     * Remove a player from the match.
     */
    public void removePlayer(UUID playerUuid) {
        DBDPlayer player = players.remove(playerUuid);
        if (player != null) {
            eventBus.publish(new PlayerLeftEvent(player), EventPriority.HIGH);
            logger.info("Player %s removed from match", player.getName());
        }
    }

    /**
     * Assign a role to a player.
     */
    public void assignRole(UUID playerUuid, PlayerRole role) {
        DBDPlayer player = players.get(playerUuid);
        if (player == null) {
            logger.warn("Attempted to assign role to non-existent player: %s", playerUuid);
            return;
        }

        if (player.getRole() == role) {
            return; // No change needed
        }

        DBDPlayer updated = player.withRole(role);
        players.put(playerUuid, updated);
        eventBus.publish(new PlayerRoleAssignedEvent(playerUuid, role, updated), EventPriority.HIGH);

        logger.info("Player %s assigned role: %s", player.getName(), role.getDisplayName());
    }

    /**
     * Change a player's state.
     */
    public void changeState(UUID playerUuid, PlayerState newState) {
        DBDPlayer player = players.get(playerUuid);
        if (player == null) {
            logger.warn("Attempted to change state of non-existent player: %s", playerUuid);
            return;
        }

        if (player.getState() == newState) {
            return; // No change needed
        }

        PlayerState oldState = player.getState();
        DBDPlayer updated = player.withState(newState);
        players.put(playerUuid, updated);
        eventBus.publish(
            new PlayerStateChangedEvent(playerUuid, oldState, newState, updated),
            EventPriority.HIGH
        );

        logger.debug("Player %s state changed: %s -> %s",
            player.getName(), oldState.getDisplayName(), newState.getDisplayName());
    }

    /**
     * Change a player's health.
     */
    public void changeHealth(UUID playerUuid, PlayerHealth newHealth) {
        DBDPlayer player = players.get(playerUuid);
        if (player == null) {
            logger.warn("Attempted to change health of non-existent player: %s", playerUuid);
            return;
        }

        if (player.getHealth() == newHealth) {
            return; // No change needed
        }

        PlayerHealth oldHealth = player.getHealth();
        DBDPlayer updated = player.withHealth(newHealth);
        players.put(playerUuid, updated);
        eventBus.publish(
            new PlayerHealthChangedEvent(playerUuid, oldHealth, newHealth, updated),
            EventPriority.HIGH
        );

        logger.debug("Player %s health changed: %s -> %s",
            player.getName(), oldHealth.getDisplayName(), newHealth.getDisplayName());
    }

    /**
     * Increment hook count for a survivor.
     */
    public void incrementHookCount(UUID playerUuid) {
        DBDPlayer player = players.get(playerUuid);
        if (player == null) {
            logger.warn("Attempted to increment hooks of non-existent player: %s", playerUuid);
            return;
        }

        if (!player.isSurvivor()) {
            logger.warn("Attempted to increment hooks for killer %s", player.getName());
            return;
        }

        DBDPlayer updated = player.withIncrementedHookCount();
        players.put(playerUuid, updated);

        logger.debug("Player %s hook count incremented to %d", player.getName(), updated.getHookCount());
    }

    /**
     * Get a player by UUID.
     */
    public DBDPlayer getPlayer(UUID playerUuid) {
        return players.get(playerUuid);
    }

    /**
     * Get a player by name (case-sensitive).
     */
    public DBDPlayer getPlayerByName(String name) {
        return players.values().stream()
            .filter(p -> p.getName().equals(name))
            .findFirst()
            .orElse(null);
    }

    /**
     * Get all players in the match.
     */
    public List<DBDPlayer> getAllPlayers() {
        return new ArrayList<>(players.values());
    }

    /**
     * Get all survivors.
     */
    public List<DBDPlayer> getSurvivors() {
        return players.values().stream()
            .filter(DBDPlayer::isSurvivor)
            .collect(Collectors.toList());
    }

    /**
     * Get all alive survivors.
     */
    public List<DBDPlayer> getAliveSurvivors() {
        return getSurvivors().stream()
            .filter(DBDPlayer::isAlive)
            .collect(Collectors.toList());
    }

    /**
     * Get the killer.
     */
    public DBDPlayer getKiller() {
        return players.values().stream()
            .filter(DBDPlayer::isKiller)
            .findFirst()
            .orElse(null);
    }

    /**
     * Check if a player is in the match.
     */
    public boolean isInGame(UUID playerUuid) {
        DBDPlayer player = players.get(playerUuid);
        return player != null && player.isInGame();
    }

    /**
     * Get total number of players.
     */
    public int getPlayerCount() {
        return players.size();
    }

    /**
     * Get total number of survivors.
     */
    public int getSurvivorCount() {
        return (int) players.values().stream()
            .filter(DBDPlayer::isSurvivor)
            .count();
    }

    /**
     * Check if killer exists.
     */
    public boolean hasKiller() {
        return getKiller() != null;
    }
}
