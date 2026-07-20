package com.cosmos.dbd.event.events;

import com.cosmos.dbd.event.GameEvent;

import java.util.Objects;

/**
 * Fired when a rescue is completed successfully.
 */
public class RescueCompletedEvent implements GameEvent {

    public static final String TYPE = "RESCUE_COMPLETED";

    private final java.util.UUID rescuerUuid;
    private final java.util.UUID hookedPlayerUuid;
    private final long timestamp;

    public RescueCompletedEvent(java.util.UUID rescuerUuid, java.util.UUID hookedPlayerUuid) {
        this.rescuerUuid = Objects.requireNonNull(rescuerUuid, "RescuerUuid cannot be null");
        this.hookedPlayerUuid = Objects.requireNonNull(hookedPlayerUuid, "HookedPlayerUuid cannot be null");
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
}
