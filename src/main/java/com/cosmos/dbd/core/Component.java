package com.cosmos.dbd.core;

import com.cosmos.dbd.CosmosDBD;
import com.cosmos.dbd.event.EventListener;
import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.util.logger.GameLogger;

/**
 * Base class for all event-listening components.
 * Provides common functionality for subscribing to and handling game events.
 */
public abstract class Component implements EventListener {

    protected GameLogger logger;

    public Component() {
        this.logger = CosmosDBD.getInstance().getGameLogger();
    }

    /**
     * Get array of event types this component subscribes to.
     * Example: {"PLAYER_JOINED", "PLAYER_LEFT", "GENERATOR_REPAIRED"}
     */
    @Override
    public abstract String[] getSubscribedEvents();

    /**
     * Handle incoming event.
     * Called by EventBus when a subscribed event is published.
     */
    @Override
    public abstract void onEvent(GameEvent event);

    protected GameLogger getLogger() {
        return logger;
    }
}
