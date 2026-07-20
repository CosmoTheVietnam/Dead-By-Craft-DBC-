package com.cosmos.dbd.event;

/**
 * Interface for objects that listen to game events.
 * Listeners subscribe to specific event types via EventBus.
 */
public interface EventListener {

    /**
     * Called by EventBus when a subscribed event is published.
     *
     * @param event The event that occurred
     */
    void onEvent(GameEvent event);

    /**
     * @return Array of event types this listener subscribes to
     *         Example: {"PLAYER_JOINED", "PLAYER_HOOKED"}
     */
    String[] getSubscribedEvents();
}
