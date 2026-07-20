package com.cosmos.dbd.generator.skillcheck;

import java.util.Random;
import java.util.UUID;

/**
 * Represents a skill check mini-game.
 * Survivors must complete within time window or fail.
 */
public class SkillCheck {

    private final UUID id;
    private final UUID playerUuid;
    private final int generatorId;
    private final long startedAt;
    private final long durationMs;  // Time to complete skill check
    private final SkillCheckResult result;  // null = not yet completed

    public SkillCheck(
        UUID playerUuid,
        int generatorId,
        long durationMs
    ) {
        this.id = UUID.randomUUID();
        this.playerUuid = playerUuid;
        this.generatorId = generatorId;
        this.startedAt = System.currentTimeMillis();
        this.durationMs = durationMs;
        this.result = null;  // Not yet completed
    }

    public UUID getId() {
        return id;
    }

    public UUID getPlayerUuid() {
        return playerUuid;
    }

    public int getGeneratorId() {
        return generatorId;
    }

    public long getStartedAt() {
        return startedAt;
    }

    public long getDurationMs() {
        return durationMs;
    }

    public SkillCheckResult getResult() {
        return result;
    }

    public boolean isCompleted() {
        return result != null || isExpired();
    }

    public boolean isExpired() {
        return System.currentTimeMillis() - startedAt > durationMs;
    }

    public long getTimeRemaining() {
        long elapsed = System.currentTimeMillis() - startedAt;
        return Math.max(0, durationMs - elapsed);
    }

    public float getProgress() {
        long elapsed = System.currentTimeMillis() - startedAt;
        return Math.min(100, (float) (elapsed * 100.0 / durationMs));
    }

    public SkillCheck withResult(SkillCheckResult result) {
        return new SkillCheck(this.playerUuid, this.generatorId, this.durationMs);
        // Note: In production, would store result differently
    }

    @Override
    public String toString() {
        return String.format(
            "SkillCheck{id=%s, player=%s, gen=%d, progress=%.1f%%}",
            id, playerUuid, generatorId, getProgress()
        );
    }
}
