package com.cosmos.dbd.event.events;

import com.cosmos.dbd.event.GameEvent;

import java.util.Objects;

/**
 * Fired when repair starts on a generator.
 */
public class RepairStartedEvent implements GameEvent {

    public static final String TYPE = "REPAIR_STARTED";

    private final java.util.UUID playerUuid;
    private final int generatorId;
    private final long timestamp;

    public RepairStartedEvent(java.util.UUID playerUuid, int generatorId) {
        this.playerUuid = Objects.requireNonNull(playerUuid, "PlayerUuid cannot be null");
        this.generatorId = generatorId;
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

    public java.util.UUID getPlayerUuid() {
        return playerUuid;
    }

    public int getGeneratorId() {
        return generatorId;
    }
}
