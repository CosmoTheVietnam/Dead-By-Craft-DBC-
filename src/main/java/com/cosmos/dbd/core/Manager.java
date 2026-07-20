package com.cosmos.dbd.core;

/**
 * Base interface for all manager components.
 * Managers handle lifecycle (initialization, shutdown) for a specific subsystem.
 */
public interface Manager {

    /**
     * Initialize the manager.
     * Called once at plugin startup.
     *
     * @throws Exception If initialization fails
     */
    void initialize() throws Exception;

    /**
     * Shutdown the manager.
     * Called during plugin shutdown or error recovery.
     */
    void shutdown();

    /**
     * Check if manager is initialized and ready.
     *
     * @return True if initialized successfully
     */
    boolean isInitialized();
}
