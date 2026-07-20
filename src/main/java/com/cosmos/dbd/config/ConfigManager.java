package com.cosmos.dbd.config;

import com.cosmos.dbd.CosmosDBD;
import com.cosmos.dbd.core.Manager;
import com.cosmos.dbd.event.EventBus;
import com.cosmos.dbd.event.events.ConfigReloadedEvent;
import com.cosmos.dbd.util.logger.GameLogger;
import org.yaml.snakeyaml.Yaml;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * Manages application configuration.
 * Loads YAML configuration files and provides access to settings.
 * Publishes ConfigReloadedEvent when configuration changes.
 */
public class ConfigManager implements Manager {

    private final CosmosDBD plugin;
    private final GameLogger logger;
    private Config currentConfig;
    private boolean initialized;
    private EventBus eventBus;

    private static final String CONFIG_FILE = "config.yml";
    private static final String CONFIG_DIR = "config";

    public ConfigManager(CosmosDBD plugin) {
        this.plugin = plugin;
        this.logger = plugin.getGameLogger();
        this.initialized = false;
    }

    @Override
    public void initialize() throws Exception {
        try {
            // Create config directory if it doesn't exist
            Path configDir = Paths.get(plugin.getDataFolder().getAbsolutePath(), CONFIG_DIR);
            Files.createDirectories(configDir);

            // Load or create config file
            Path configPath = Paths.get(plugin.getDataFolder().getAbsolutePath(), CONFIG_FILE);
            if (!Files.exists(configPath)) {
                createDefaultConfig(configPath);
            }

            // Load configuration
            loadConfig(configPath);

            initialized = true;
            logger.info("ConfigManager initialized successfully");
        } catch (Exception e) {
            logger.error("Failed to initialize ConfigManager: %s", e.getMessage());
            throw e;
        }
    }

    @Override
    public void shutdown() {
        initialized = false;
        currentConfig = null;
        logger.info("ConfigManager shutdown");
    }

    @Override
    public boolean isInitialized() {
        return initialized;
    }

    /**
     * Load configuration from file.
     */
    public void loadConfig(Path configPath) throws IOException {
        Yaml yaml = new Yaml();

        try (InputStream input = new FileInputStream(configPath.toFile())) {
            @SuppressWarnings("unchecked")
            Map<String, Object> data = yaml.load(input);

            if (data == null) {
                data = new HashMap<>();
            }

            // Validate configuration
            if (!validateConfig(data)) {
                logger.warn("Configuration validation failed, using defaults");
                data = getDefaultConfigData();
            }

            currentConfig = new DefaultConfig(data);
            logger.info("Configuration loaded from %s", configPath.getFileName());

            // Notify listeners of config reload
            if (eventBus != null) {
                eventBus.publish(new ConfigReloadedEvent(CONFIG_FILE, true));
            }
        } catch (IOException e) {
            logger.error("Failed to load configuration: %s", e.getMessage());
            currentConfig = new DefaultConfig(getDefaultConfigData());
            throw e;
        }
    }

    /**
     * Reload configuration from disk.
     * Can be called during runtime to refresh settings.
     */
    public void reloadConfig() {
        try {
            Path configPath = Paths.get(plugin.getDataFolder().getAbsolutePath(), CONFIG_FILE);
            loadConfig(configPath);
            logger.info("Configuration reloaded successfully");
        } catch (IOException e) {
            logger.error("Failed to reload configuration: %s", e.getMessage());
            if (eventBus != null) {
                eventBus.publish(new ConfigReloadedEvent(CONFIG_FILE, false));
            }
        }
    }

    /**
     * Get current configuration.
     */
    public Config getConfig() {
        if (currentConfig == null) {
            currentConfig = new DefaultConfig(getDefaultConfigData());
        }
        return currentConfig;
    }

    /**
     * Set the EventBus for publishing configuration change events.
     * Called by the main plugin after EventBus is initialized.
     */
    public void setEventBus(EventBus eventBus) {
        this.eventBus = eventBus;
    }

    /**
     * Create default configuration file.
     */
    private void createDefaultConfig(Path configPath) throws IOException {
        Map<String, Object> data = getDefaultConfigData();
        Yaml yaml = new Yaml();

        try (Writer writer = new FileWriter(configPath.toFile())) {
            yaml.dump(data, writer);
            logger.info("Default configuration created at %s", configPath.getFileName());
        }
    }

    /**
     * Get default configuration data.
     */
    private Map<String, Object> getDefaultConfigData() {
        Map<String, Object> data = new HashMap<>();

        // Game settings
        Map<String, Object> game = new HashMap<>();
        game.put("max-players-per-game", 5);
        game.put("min-players-to-start", 5);
        game.put("lobby-countdown-seconds", 30);
        game.put("match-timeout-minutes", 30);
        data.put("game", game);

        // Generator settings
        Map<String, Object> generators = new HashMap<>();
        Map<String, Object> repair = new HashMap<>();
        repair.put("base-time-seconds", 80);
        repair.put("skill-check-frequency", 3);
        repair.put("skill-check-duration-ticks", 40);
        generators.put("repair", repair);
        generators.put("total-generators", 7);
        generators.put("required-to-escape", 5);
        data.put("generators", generators);

        // Hook settings
        Map<String, Object> hooks = new HashMap<>();
        hooks.put("total-hooks", 16);
        Map<String, Object> stages = new HashMap<>();
        stages.put("stage-1-duration-seconds", 60);
        stages.put("stage-2-duration-seconds", 60);
        stages.put("stage-3-instant-death", true);
        hooks.put("stages", stages);
        data.put("hooks", hooks);

        // Killer settings
        Map<String, Object> killer = new HashMap<>();
        killer.put("speed-multiplier", 1.0);
        killer.put("lunge-cooldown-seconds", 3);
        data.put("killer", killer);

        // Exit gates
        Map<String, Object> gates = new HashMap<>();
        gates.put("power-time-seconds", 20);
        gates.put("total-gates", 2);
        data.put("gates", gates);

        // Endgame settings
        Map<String, Object> endgame = new HashMap<>();
        endgame.put("collapse-delay-seconds", 120);
        endgame.put("collapse-damage-per-second", 1);
        data.put("endgame", endgame);

        // Debug settings
        Map<String, Object> debug = new HashMap<>();
        debug.put("debug-mode", false);
        debug.put("log-events", false);
        data.put("debug", debug);

        return data;
    }

    /**
     * Validate configuration data.
     */
    private boolean validateConfig(Map<String, Object> data) {
        if (data == null) {
            return false;
        }

        // Check for required top-level sections
        String[] requiredSections = {"game", "generators", "hooks", "killer", "gates", "endgame"};
        for (String section : requiredSections) {
            if (!data.containsKey(section)) {
                logger.warn("Missing required config section: %s", section);
                return false;
            }
        }

        return true;
    }
}
