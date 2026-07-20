package com.cosmos.dbd.event.events;

import com.cosmos.dbd.event.GameEvent;

/**
 * Fired when configuration is reloaded.
 * Allows all managers to refresh their settings.
 */
public class ConfigReloadedEvent implements GameEvent {

    public static final String TYPE = "CONFIG_RELOADED";

    private final long timestamp;
    private final String configFile;
    private final boolean success;

    public ConfigReloadedEvent(String configFile, boolean success) {
        this.timestamp = System.currentTimeMillis();
        this.configFile = configFile;
        this.success = success;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public long getTimestamp() {
        return timestamp;
    }

    public String getConfigFile() {
        return configFile;
    }

    public boolean isSuccess() {
        return success;
    }
}
