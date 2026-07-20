package com.cosmos.dbd.event.events;

import com.cosmos.dbd.event.GameEvent;

import java.util.Objects;

/**
 * Fired when repair progress is made on a generator.
 */
public class RepairProgressedEvent implements GameEvent {

    public static final String TYPE = "REPAIR_PROGRESSED";

    private final java.util.UUID playerUuid;
    private final int generatorId;
    private final float progress;
    private final long timestamp;

    public RepairProgressedEvent(java.util.UUID playerUuid, int generatorId, float progress) {
        this.playerUuid = Objects.requireNonNull(playerUuid, "PlayerUuid cannot be null");
        this.generatorId = generatorId;
        this.progress = progress;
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

    public float getProgress() {
        return progress;
    }
}
