package com.cosmos.dbd.event.events;

import com.cosmos.dbd.event.GameEvent;

/**
 * Fired when a generator is fully repaired.
 */
public class GeneratorRepairedEvent implements GameEvent {

    public static final String TYPE = "GENERATOR_REPAIRED";

    private final int generatorId;
    private final long timestamp;

    public GeneratorRepairedEvent(int generatorId) {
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

    public int getGeneratorId() {
        return generatorId;
    }
}
