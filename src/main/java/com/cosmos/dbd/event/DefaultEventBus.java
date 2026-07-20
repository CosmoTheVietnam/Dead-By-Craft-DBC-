package com.cosmos.dbd.event;

import com.cosmos.dbd.util.logger.GameLogger;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Default implementation of EventBus.
 * Handles synchronous event publishing with priority-based listener notification.
 */
public class DefaultEventBus implements EventBus {

    private final GameLogger logger;
    private volatile boolean initialized;

    // Map of event type -> list of (listener, priority) pairs
    private final Map<String, List<ListenerEntry>> subscribers;

    // Lock for thread-safe subscriber management
    private final Object lock = new Object();

    public DefaultEventBus(GameLogger logger) {
        this.logger = logger;
        this.subscribers = new ConcurrentHashMap<>();
        this.initialized = false;
    }

    @Override
    public void initialize() throws Exception {
        synchronized (lock) {
            if (initialized) {
                logger.warn("EventBus already initialized");
                return;
            }

            subscribers.clear();
            initialized = true;
            logger.info("EventBus initialized successfully");
        }
    }

    @Override
    public void shutdown() {
        synchronized (lock) {
            clearAllListeners();
            initialized = false;
            logger.info("EventBus shutdown complete");
        }
    }

    @Override
    public boolean isInitialized() {
        return initialized;
    }

    @Override
    public void subscribe(EventListener listener) {
        subscribe(listener, EventPriority.NORMAL);
    }

    @Override
    public void subscribe(EventListener listener, EventPriority priority) {
        if (listener == null) {
            logger.warn("Attempted to subscribe null listener");
            return;
        }

        String[] eventTypes = listener.getSubscribedEvents();
        if (eventTypes == null || eventTypes.length == 0) {
            logger.warn("Listener %s has no subscribed events", listener.getClass().getSimpleName());
            return;
        }

        synchronized (lock) {
            for (String eventType : eventTypes) {
                if (eventType == null || eventType.isEmpty()) {
                    logger.warn("Attempted to subscribe to null/empty event type");
                    continue;
                }

                subscribers.computeIfAbsent(eventType, k -> new ArrayList<>())
                        .add(new ListenerEntry(listener, priority));
            }

            logger.debug("Subscribed %s to %d event types", 
                listener.getClass().getSimpleName(), eventTypes.length);
        }

        // Sort subscribers by priority after adding new listener
        sortSubscribersByPriority();
    }

    @Override
    public void unsubscribe(EventListener listener) {
        if (listener == null) {
            return;
        }

        synchronized (lock) {
            subscribers.values().forEach(list -> 
                list.removeIf(entry -> entry.listener == listener)
            );

            // Clean up empty lists
            subscribers.entrySet().removeIf(entry -> entry.getValue().isEmpty());

            logger.debug("Unsubscribed %s from all events", 
                listener.getClass().getSimpleName());
        }
    }

    @Override
    public void publish(GameEvent event) {
        publish(event, EventPriority.NORMAL);
    }

    @Override
    public void publish(GameEvent event, EventPriority priority) {
        if (event == null) {
            logger.warn("Attempted to publish null event");
            return;
        }

        if (!initialized) {
            logger.warn("EventBus not initialized, event %s discarded", event.getType());
            return;
        }

        String eventType = event.getType();
        List<ListenerEntry> listeners;

        synchronized (lock) {
            listeners = subscribers.get(eventType);
            if (listeners == null || listeners.isEmpty()) {
                return; // No listeners for this event type
            }

            // Create a copy to avoid concurrent modification
            listeners = new ArrayList<>(listeners);
        }

        // Notify listeners (outside of lock to prevent deadlocks)
        for (ListenerEntry entry : listeners) {
            try {
                entry.listener.onEvent(event);
            } catch (Exception e) {
                logger.error("Error handling event %s in listener %s: %s",
                    eventType,
                    entry.listener.getClass().getSimpleName(),
                    e.getMessage());
            }
        }
    }

    @Override
    public int getListenerCount(String eventType) {
        if (eventType == null || eventType.isEmpty()) {
            return 0;
        }

        synchronized (lock) {
            List<ListenerEntry> listeners = subscribers.get(eventType);
            return listeners == null ? 0 : listeners.size();
        }
    }

    @Override
    public void clearAllListeners() {
        synchronized (lock) {
            int totalListeners = subscribers.values().stream()
                .mapToInt(List::size)
                .sum();

            subscribers.clear();

            logger.info("Cleared %d listeners from EventBus", totalListeners);
        }
    }

    /**
     * Sort all subscriber lists by priority (highest first).
     * Called after adding a new listener.
     */
    private void sortSubscribersByPriority() {
        synchronized (lock) {
            subscribers.values().forEach(list -> 
                list.sort((a, b) -> Integer.compare(
                    a.priority.getLevel(),
                    b.priority.getLevel()
                ))
            );
        }
    }

    /**
     * Entry holding a listener and its priority.
     */
    private static class ListenerEntry {
        final EventListener listener;
        final EventPriority priority;

        ListenerEntry(EventListener listener, EventPriority priority) {
            this.listener = listener;
            this.priority = priority;
        }
    }
}
