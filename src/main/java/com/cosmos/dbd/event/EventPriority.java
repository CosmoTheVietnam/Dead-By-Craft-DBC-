package com.cosmos.dbd.event;

/**
 * Priority levels for event listeners.
 * Higher priority listeners are notified first.
 */
public enum EventPriority {
    HIGHEST(0),
    HIGH(1),
    NORMAL(2),
    LOW(3),
    LOWEST(4);

    private final int level;

    EventPriority(int level) {
        this.level = level;
    }

    public int getLevel() {
        return level;
    }

    /**
     * Check if this priority is higher than another.
     */
    public boolean isHigherThan(EventPriority other) {
        return this.level < other.level;
    }
}
