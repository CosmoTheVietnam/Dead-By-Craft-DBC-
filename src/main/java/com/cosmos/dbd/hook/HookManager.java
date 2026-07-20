package com.cosmos.dbd.hook;

import com.cosmos.dbd.core.Component;
import com.cosmos.dbd.core.Manager;
import com.cosmos.dbd.event.EventBus;
import com.cosmos.dbd.event.EventPriority;
import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.event.events.*;
import com.cosmos.dbd.hook.rescue.RescueManager;
import com.cosmos.dbd.player.DBDPlayer;
import com.cosmos.dbd.player.PlayerManager;
import com.cosmos.dbd.util.logger.GameLogger;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Manages all hooks on the map.
 * Handles hooking survivors, advancing stages, and rescues.
 */
public class HookManager extends Component implements Manager {

    private final Map<Integer, Hook> hooks;
    private final EventBus eventBus;
    private final PlayerManager playerManager;
    private final RescueManager rescueManager;
    private boolean initialized;

    private static final int TOTAL_HOOKS = 16;

    public HookManager(EventBus eventBus, PlayerManager playerManager) {
        this.eventBus = eventBus;
        this.playerManager = playerManager;
        this.hooks = new ConcurrentHashMap<>();
        this.rescueManager = new RescueManager(logger);
        this.initialized = false;
    }

    @Override
    public void initialize() throws Exception {
        try {
            hooks.clear();
            initializeHooks();
            eventBus.subscribe(this, EventPriority.HIGH);
            initialized = true;
            logger.info("HookManager initialized with %d hooks", hooks.size());
        } catch (Exception e) {
            logger.error("Failed to initialize HookManager: %s", e.getMessage());
            throw e;
        }
    }

    @Override
    public void shutdown() {
        eventBus.unsubscribe(this);
        hooks.clear();
        rescueManager.clearAll();
        initialized = false;
        logger.info("HookManager shutdown");
    }

    @Override
    public boolean isInitialized() {
        return initialized;
    }

    @Override
    public String[] getSubscribedEvents() {
        return new String[] {
            PlayerLeftEvent.TYPE,
            PlayerStateChangedEvent.TYPE
        };
    }

    @Override
    public void onEvent(GameEvent event) {
        // Handle player disconnect - unhook them
        if (event.getType().equals(PlayerLeftEvent.TYPE)) {
            PlayerLeftEvent e = (PlayerLeftEvent) event;
            unhookSurvivor(e.getPlayer().getUuid());
        }
    }

    /**
     * Initialize default hooks.
     */
    private void initializeHooks() {
        for (int i = 0; i < TOTAL_HOOKS; i++) {
            Hook hook = new Hook(
                i,
                "Hook-" + i,
                HookState.EMPTY,
                null,
                HookStage.FIRST,
                0
            );
            hooks.put(i, hook);
        }
    }

    /**
     * Hook a survivor on the nearest available hook.
     */
    public void hookSurvivor(UUID survivorUuid) {
        DBDPlayer survivor = playerManager.getPlayer(survivorUuid);
        if (survivor == null || survivor.isSurvivor()) {
            logger.warn("Cannot hook player %s", survivorUuid);
            return;
        }

        // Find empty hook
        Hook emptyHook = findEmptyHook();
        if (emptyHook == null) {
            logger.warn("No empty hooks available");
            return;
        }

        hookSurvivorOnSpecificHook(survivorUuid, emptyHook.getId());
    }

    /**
     * Hook survivor on specific hook.
     */
    public void hookSurvivorOnSpecificHook(UUID survivorUuid, int hookId) {
        Hook hook = hooks.get(hookId);
        if (hook == null || !hook.isEmpty()) {
            logger.warn("Cannot hook on hook %d", hookId);
            return;
        }

        DBDPlayer survivor = playerManager.getPlayer(survivorUuid);
        if (survivor == null) {
            return;
        }

        Hook updated = hook.withPlayer(survivor);
        hooks.put(hookId, updated);

        // Update player state
        playerManager.changeState(survivorUuid, com.cosmos.dbd.player.PlayerState.HOOKED);

        eventBus.publish(new PlayerHookedEvent(survivorUuid, hookId, HookStage.FIRST), EventPriority.HIGH);
        logger.info("Player %s hooked on hook %d", survivor.getName(), hookId);
    }

    /**
     * Unhook a survivor.
     */
    public void unhookSurvivor(UUID survivorUuid) {
        Hook occupiedHook = null;
        for (Hook hook : hooks.values()) {
            if (hook.isOccupied() && hook.getHookedPlayer().getUuid().equals(survivorUuid)) {
                occupiedHook = hook;
                break;
            }
        }

        if (occupiedHook == null) {
            return;
        }

        Hook updated = occupiedHook.withPlayer(null);
        hooks.put(occupiedHook.getId(), updated);

        // Update player state
        playerManager.changeState(survivorUuid, com.cosmos.dbd.player.PlayerState.ALIVE);

        eventBus.publish(new PlayerUnhookedEvent(survivorUuid, occupiedHook.getId()), EventPriority.HIGH);
        logger.info("Player %s unhooked from hook %d", survivorUuid, occupiedHook.getId());
    }

    /**
     * Advance hook stage (called when timer expires).
     */
    public void advanceHookStage(int hookId) {
        Hook hook = hooks.get(hookId);
        if (hook == null || hook.isEmpty()) {
            return;
        }

        HookStage nextStage = hook.getCurrentStage().getNextStage();
        Hook updated = hook.withStage(nextStage);
        hooks.put(hookId, updated);

        UUID hookedUuid = hook.getHookedPlayer().getUuid();

        if (nextStage.isInstantDeath()) {
            // Player dies
            playerManager.changeState(hookedUuid, com.cosmos.dbd.player.PlayerState.DEAD);
            eventBus.publish(new PlayerDeadEvent(hookedUuid, "hook"), EventPriority.HIGH);
            unhookSurvivor(hookedUuid);
            logger.info("Player %s died on hook", hookedUuid);
        } else {
            // Stage advanced
            eventBus.publish(new HookStageAdvancedEvent(hookId, nextStage), EventPriority.NORMAL);
            logger.debug("Hook %d advanced to %s", hookId, nextStage.getDisplayName());
        }
    }

    /**
     * Find an empty hook.
     */
    public Hook findEmptyHook() {
        return hooks.values().stream()
            .filter(Hook::isEmpty)
            .findFirst()
            .orElse(null);
    }

    /**
     * Get a hook by ID.
     */
    public Hook getHook(int hookId) {
        return hooks.get(hookId);
    }

    /**
     * Get all hooks.
     */
    public List<Hook> getAllHooks() {
        return new ArrayList<>(hooks.values());
    }

    /**
     * Get all occupied hooks.
     */
    public List<Hook> getOccupiedHooks() {
        return hooks.values().stream()
            .filter(Hook::isOccupied)
            .collect(Collectors.toList());
    }

    /**
     * Get count of occupied hooks.
     */
    public int getOccupiedCount() {
        return (int) hooks.values().stream()
            .filter(Hook::isOccupied)
            .count();
    }

    /**
     * Update all hooks (check for stage advancement).
     */
    public void update() {
        rescueManager.updateExpiredRescues();

        // Check for hook stage advancement
        for (Hook hook : hooks.values()) {
            if (hook.isOccupied()) {
                long timeOnHook = hook.getTimeOnHook();
                long stageLimit = hook.getCurrentStage().getDurationMs();

                if (timeOnHook > stageLimit) {
                    advanceHookStage(hook.getId());
                }
            }
        }
    }
}
