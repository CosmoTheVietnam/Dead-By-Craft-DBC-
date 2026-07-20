package com.cosmos.dbd.event.events;

import com.cosmos.dbd.event.GameEvent;

import java.util.Objects;

/**
 * Fired when a rescue attempt is initiated.
 */
public class RescueAttemptedEvent implements GameEvent {

    public static final String TYPE = "RESCUE_ATTEMPTED";

    private final java.util.UUID rescuerUuid;
    private final java.util.UUID hookedPlayerUuid;
    private final int hookId;
    private final long timestamp;

    public RescueAttemptedEvent(java.util.UUID rescuerUuid, java.util.UUID hookedPlayerUuid, int hookId) {
        this.rescuerUuid = Objects.requireNonNull(rescuerUuid, "RescuerUuid cannot be null");
        this.hookedPlayerUuid = Objects.requireNonNull(hookedPlayerUuid, "HookedPlayerUuid cannot be null");
        this.hookId = hookId;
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

    public java.util.UUID getRescuerUuid() {
        return rescuerUuid;
    }

    public java.util.UUID getHookedPlayerUuid() {
        return hookedPlayerUuid;
    }

    public int getHookId() {
        return hookId;
    }
}
