package com.cosmos.dbd.event;

/**
 * Base interface for all game events.
 * Events flow through the EventBus to notify listeners.
 */
public interface GameEvent {

    /**
     * @return Event type identifier (e.g., "PLAYER_JOINED", "GENERATOR_REPAIRED")
     */
    String getType();

    /**
     * @return System timestamp in milliseconds when event occurred
     */
    long getTimestamp();
}
