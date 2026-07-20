package com.cosmos.dbd.config;

/**
 * A subsection of configuration, typically for a specific feature.
 * Example: "generators" section contains generator-specific settings.
 */
public interface ConfigSection extends Config {

    /**
     * Get the path of this section in the full config.
     * Example: "generators.repair.base-time"
     *
     * @return The path string
     */
    String getCurrentPath();
}
