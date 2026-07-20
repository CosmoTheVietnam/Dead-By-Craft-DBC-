package com.cosmos.dbd.config;

import java.util.List;
import java.util.Map;

/**
 * Interface for accessing configuration values.
 * Abstracts away the underlying storage mechanism (YAML, JSON, etc.).
 */
public interface Config {

    /**
     * Get an integer value from config.
     *
     * @param key The configuration key
     * @param defaultValue The value to return if key not found
     * @return The integer value or default
     */
    int getInt(String key, int defaultValue);

    /**
     * Get a string value from config.
     *
     * @param key The configuration key
     * @param defaultValue The value to return if key not found
     * @return The string value or default
     */
    String getString(String key, String defaultValue);

    /**
     * Get a boolean value from config.
     *
     * @param key The configuration key
     * @param defaultValue The value to return if key not found
     * @return The boolean value or default
     */
    boolean getBoolean(String key, boolean defaultValue);

    /**
     * Get a double value from config.
     *
     * @param key The configuration key
     * @param defaultValue The value to return if key not found
     * @return The double value or default
     */
    double getDouble(String key, double defaultValue);

    /**
     * Get a list value from config.
     *
     * @param key The configuration key
     * @return The list or empty list if not found
     */
    List<?> getList(String key);

    /**
     * Get a configuration section (sub-config).
     *
     * @param key The configuration key
     * @return A ConfigSection or null if not found
     */
    ConfigSection getSection(String key);

    /**
     * Check if a key exists in config.
     *
     * @param key The configuration key
     * @return True if key exists
     */
    boolean has(String key);

    /**
     * Set a value in config.
     * Note: Changes are typically not persisted without explicit save.
     *
     * @param key The configuration key
     * @param value The value to set
     */
    void set(String key, Object value);

    /**
     * Get the root configuration data as a map.
     * Useful for debugging or bulk operations.
     *
     * @return Map of all configuration data
     */
    Map<String, Object> getAll();
}
