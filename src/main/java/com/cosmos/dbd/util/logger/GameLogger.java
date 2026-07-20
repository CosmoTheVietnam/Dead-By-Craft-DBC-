package com.cosmos.dbd.util.logger;

import java.util.logging.Logger;

/**
 * Wrapper around Bukkit's logger with CosmosDBD-specific formatting.
 */
public class GameLogger {

    private final Logger logger;
    private static final String PREFIX = "[CosmosDBD] ";

    public GameLogger(Logger logger) {
        this.logger = logger;
    }

    public void info(String message, Object... args) {
        logger.info(PREFIX + String.format(message, args));
    }

    public void warn(String message, Object... args) {
        logger.warning(PREFIX + String.format(message, args));
    }

    public void error(String message, Object... args) {
        logger.severe(PREFIX + String.format(message, args));
    }

    public void error(String message, Exception exception) {
        logger.severe(PREFIX + message + ": " + exception.getMessage());
        exception.printStackTrace();
    }

    public void debug(String message, Object... args) {
        // Can be toggled with config
        logger.fine(PREFIX + "[DEBUG] " + String.format(message, args));
    }
}
