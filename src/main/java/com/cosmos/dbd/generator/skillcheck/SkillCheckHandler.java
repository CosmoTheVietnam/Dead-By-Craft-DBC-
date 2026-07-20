package com.cosmos.dbd.generator.skillcheck;

import com.cosmos.dbd.util.logger.GameLogger;

import java.util.*;

/**
 * Manages skill check mini-games.
 * Triggered randomly during repairs.
 */
public class SkillCheckHandler {

    private final GameLogger logger;
    private final Map<UUID, SkillCheck> activeChecks;
    private final Random random;

    private static final int SKILL_CHECK_FREQUENCY = 3;  // Triggers ~every 3 seconds
    private static final long SKILL_CHECK_DURATION_MS = 2000;  // 2 seconds to complete

    public SkillCheckHandler(GameLogger logger) {
        this.logger = logger;
        this.activeChecks = new ConcurrentHashMap<>();
        this.random = new Random();
    }

    /**
     * Trigger a random skill check for a repairing survivor.
     */
    public SkillCheck triggerSkillCheck(UUID playerUuid, int generatorId) {
        if (random.nextInt(100) < SKILL_CHECK_FREQUENCY * 10) {
            SkillCheck check = new SkillCheck(playerUuid, generatorId, SKILL_CHECK_DURATION_MS);
            activeChecks.put(check.getId(), check);
            logger.debug("Skill check triggered for player %s on generator %d", playerUuid, generatorId);
            return check;
        }
        return null;
    }

    /**
     * Complete a skill check with result.
     */
    public SkillCheckResult completeSkillCheck(UUID skillCheckId, boolean playerSucceeded) {
        SkillCheck check = activeChecks.remove(skillCheckId);
        if (check == null) {
            return null;
        }

        if (check.isExpired() && !playerSucceeded) {
            return SkillCheckResult.FAILED;
        }

        return playerSucceeded ? SkillCheckResult.SUCCESS : SkillCheckResult.FAILED;
    }

    /**
     * Get active skill check.
     */
    public SkillCheck getActiveCheck(UUID skillCheckId) {
        return activeChecks.get(skillCheckId);
    }

    /**
     * Check and clean up expired checks.
     */
    public void updateExpiredChecks() {
        activeChecks.values().removeIf(check -> check.isExpired() && check.getResult() == null);
    }

    /**
     * Clear all active checks.
     */
    public void clearAll() {
        activeChecks.clear();
    }
}
