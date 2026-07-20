package com.cosmos.dbd.hook.rescue;

import java.util.UUID;

/**
 * Represents a rescue attempt.
 * One survivor attempting to unhook another.
 */
public class Rescue {

    private final UUID id;
    private final UUID rescuerUuid;
    private final UUID hookedPlayerUuid;
    private final int hookId;
    private final long startedAt;
    private final long durationMs;  // Time to complete rescue
    private RescueState state;

    private static final long RESCUE_DURATION_MS = 10000;  // 10 seconds

    public Rescue(
        UUID rescuerUuid,
        UUID hookedPlayerUuid,
        int hookId
    ) {
        this.id = UUID.randomUUID();
        this.rescuerUuid = rescuerUuid;
        this.hookedPlayerUuid = hookedPlayerUuid;
        this.hookId = hookId;
        this.startedAt = System.currentTimeMillis();
        this.durationMs = RESCUE_DURATION_MS;
        this.state = RescueState.INITIATING;
    }

    public UUID getId() {
        return id;
    }

    public UUID getRescuerUuid() {
        return rescuerUuid;
    }

    public UUID getHookedPlayerUuid() {
        return hookedPlayerUuid;
    }

    public int getHookId() {
        return hookId;
    }

    public long getStartedAt() {
        return startedAt;
    }

    public long getDurationMs() {
        return durationMs;
    }

    public RescueState getState() {
        return state;
    }

    public void setState(RescueState newState) {
        this.state = newState;
    }

    public boolean isCompleted() {
        return state.isCompleted();
    }

    public long getTimeRemaining() {
        long elapsed = System.currentTimeMillis() - startedAt;
        return Math.max(0, durationMs - elapsed);
    }

    public float getProgress() {
        long elapsed = System.currentTimeMillis() - startedAt;
        return Math.min(100, (float) (elapsed * 100.0 / durationMs));
    }

    public boolean isExpired() {
        return System.currentTimeMillis() - startedAt > durationMs;
    }

    @Override
    public String toString() {
        return String.format(
            "Rescue{id=%s, rescuer=%s, hooked=%s, progress=%.1f%%}",
            id, rescuerUuid, hookedPlayerUuid, getProgress()
        );
    }
}
