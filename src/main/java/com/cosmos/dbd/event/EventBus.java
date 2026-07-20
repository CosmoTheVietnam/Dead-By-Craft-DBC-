package com.cosmos.dbd.event;

import com.cosmos.dbd.core.Manager;

/**
 * Central event bus for publishing and subscribing to game events.
 * Implements pub-sub pattern for loose coupling between systems.
 */
public interface EventBus extends Manager {

    /**
     * Subscribe a listener to receive events.
     * Listener will be notified of all subscribed event types at NORMAL priority.
     *
     * @param listener The listener to subscribe
     */
    void subscribe(EventListener listener);

    /**
     * Subscribe a listener with specific priority.
     * Higher priority listeners are notified first.
     *
     * @param listener The listener to subscribe
     * @param priority The priority level for this listener
     */
    void subscribe(EventListener listener, EventPriority priority);

    /**
     * Unsubscribe a listener from all events.
     *
     * @param listener The listener to unsubscribe
     */
    void unsubscribe(EventListener listener);

    /**
     * Publish an event at NORMAL priority.
     * All subscribed listeners will be notified synchronously.
     *
     * @param event The event to publish
     */
    void publish(GameEvent event);

    /**
     * Publish an event with specific priority handling.
     *
     * @param event The event to publish
     * @param priority The priority level for this event
     */
    void publish(GameEvent event, EventPriority priority);

    /**
     * Get count of listeners subscribed to an event type.
     * Useful for debugging and monitoring.
     *
     * @param eventType The event type to check
     * @return Number of listeners
     */
    int getListenerCount(String eventType);

    /**
     * Clear all listeners.
     * Used during shutdown.
     */
    void clearAllListeners();
}
