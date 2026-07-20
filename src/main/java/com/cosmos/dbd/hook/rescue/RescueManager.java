package com.cosmos.dbd.hook.rescue;

import com.cosmos.dbd.util.logger.GameLogger;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages rescue attempts (unhooking survivors).
 */
public class RescueManager {

    private final GameLogger logger;
    private final Map<UUID, Rescue> activeRescues;

    public RescueManager(GameLogger logger) {
        this.logger = logger;
        this.activeRescues = new ConcurrentHashMap<>();
    }

    /**
     * Start a rescue attempt.
     */
    public Rescue initiateRescue(UUID rescuerUuid, UUID hookedPlayerUuid, int hookId) {
        Rescue rescue = new Rescue(rescuerUuid, hookedPlayerUuid, hookId);
        rescue.setState(RescueState.IN_PROGRESS);
        activeRescues.put(rescue.getId(), rescue);

        logger.debug("Rescue initiated: %s attempting to rescue %s", rescuerUuid, hookedPlayerUuid);
        return rescue;
    }

    /**
     * Complete a rescue successfully.
     */
    public void completeRescue(UUID rescueId) {
        Rescue rescue = activeRescues.get(rescueId);
        if (rescue != null) {
            rescue.setState(RescueState.SUCCESSFUL);
            logger.debug("Rescue completed: %s rescued %s", rescue.getRescuerUuid(), rescue.getHookedPlayerUuid());
        }
    }

    /**
     * Fail a rescue attempt.
     */
    public void failRescue(UUID rescueId) {
        Rescue rescue = activeRescues.get(rescueId);
        if (rescue != null) {
            rescue.setState(RescueState.FAILED);
            logger.debug("Rescue failed: %s could not rescue %s", rescue.getRescuerUuid(), rescue.getHookedPlayerUuid());
        }
    }

    /**
     * Cancel a rescue attempt.
     */
    public void cancelRescue(UUID rescueId) {
        Rescue rescue = activeRescues.remove(rescueId);
        if (rescue != null) {
            rescue.setState(RescueState.CANCELED);
        }
    }

    /**
     * Get active rescue.
     */
    public Rescue getActiveRescue(UUID rescueId) {
        return activeRescues.get(rescueId);
    }

    /**
     * Get rescue by hooked player.
     */
    public Rescue getRescueForPlayer(UUID hookedPlayerUuid) {
        return activeRescues.values().stream()
            .filter(r -> r.getHookedPlayerUuid().equals(hookedPlayerUuid))
            .findFirst()
            .orElse(null);
    }

    /**
     * Update and clean up expired rescues.
     */
    public void updateExpiredRescues() {
        activeRescues.values().forEach(rescue -> {
            if (rescue.isExpired() && !rescue.isCompleted()) {
                rescue.setState(RescueState.FAILED);
            }
        });

        // Remove completed rescues
        activeRescues.values().removeIf(Rescue::isCompleted);
    }

    /**
     * Clear all rescues.
     */
    public void clearAll() {
        activeRescues.clear();
    }
}
