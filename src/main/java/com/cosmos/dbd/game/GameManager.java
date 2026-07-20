package com.cosmos.dbd.game;

import com.cosmos.dbd.core.Component;
import com.cosmos.dbd.core.Manager;
import com.cosmos.dbd.event.EventBus;
import com.cosmos.dbd.event.EventPriority;
import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.game.state.*;
import com.cosmos.dbd.generator.GeneratorManager;
import com.cosmos.dbd.hook.HookManager;
import com.cosmos.dbd.player.PlayerManager;
import com.cosmos.dbd.util.logger.GameLogger;

import java.util.Objects;

/**
 * Main game orchestrator.
 * Coordinates all managers and game state transitions.
 * Runs the main game loop.
 */
public class GameManager extends Component implements Manager {

    private final EventBus eventBus;
    private final PlayerManager playerManager;
    private final GeneratorManager generatorManager;
    private final HookManager hookManager;
    private GameStateContext stateContext;
    private GameInstance currentGame;
    private boolean initialized;
    private boolean gameRunning;

    public GameManager(
        EventBus eventBus,
        PlayerManager playerManager,
        GeneratorManager generatorManager,
        HookManager hookManager
    ) {
        this.eventBus = Objects.requireNonNull(eventBus, "EventBus cannot be null");
        this.playerManager = Objects.requireNonNull(playerManager, "PlayerManager cannot be null");
        this.generatorManager = Objects.requireNonNull(generatorManager, "GeneratorManager cannot be null");
        this.hookManager = Objects.requireNonNull(hookManager, "HookManager cannot be null");
        this.initialized = false;
        this.gameRunning = false;
    }

    @Override
    public void initialize() throws Exception {
        try {
            eventBus.subscribe(this, EventPriority.HIGHEST);
            initialized = true;
            logger.info("GameManager initialized successfully");
        } catch (Exception e) {
            logger.error("Failed to initialize GameManager: %s", e.getMessage());
            throw e;
        }
    }

    @Override
    public void shutdown() {
        if (gameRunning) {
            endGame("Server shutting down");
        }
        eventBus.unsubscribe(this);
        initialized = false;
        logger.info("GameManager shutdown");
    }

    @Override
    public boolean isInitialized() {
        return initialized;
    }

    @Override
    public String[] getSubscribedEvents() {
        return new String[] {}; // Listen to all events via game state
    }

    @Override
    public void onEvent(GameEvent event) {
        if (stateContext != null) {
            stateContext.handleEvent(event);
        }
    }

    /**
     * Start a new game.
     * Creates game instance and transitions to LOBBY state.
     */
    public void startNewGame() {
        if (gameRunning) {
            logger.warn("Game already running");
            return;
        }

        currentGame = new GameInstance();
        stateContext = new GameStateContext(currentGame, eventBus, logger);
        stateContext.setState(new LobbyState());
        gameRunning = true;

        logger.info("New game started: %s", currentGame.getId());
    }

    /**
     * End the current game.
     */
    public void endGame(String reason) {
        if (!gameRunning || currentGame == null) {
            return;
        }

        gameRunning = false;
        if (stateContext != null) {
            stateContext.setState(new FinishedState());
        }

        logger.info("Game ended: %s - Reason: %s", currentGame.getId(), reason);
    }

    /**
     * Main game loop - called every server tick.
     */
    public void update() {
        if (!gameRunning || stateContext == null) {
            return;
        }

        try {
            // Update game state machine
            stateContext.update();

            // Update sub-systems based on current phase
            switch (stateContext.getCurrentPhase()) {
                case PLAYING:
                    generatorManager.update();
                    hookManager.update();
                    break;
                case ENDGAME:
                    generatorManager.update();
                    hookManager.update();
                    break;
                default:
                    break;
            }
        } catch (Exception e) {
            logger.error("Error in game update: %s", e.getMessage());
            endGame("Internal error");
        }
    }

    /**
     * Add a player to the current game.
     */
    public void addPlayerToGame(String playerName) {
        if (!gameRunning || currentGame == null) {
            logger.warn("Cannot add player: game not running");
            return;
        }

        var player = playerManager.getPlayerByName(playerName);
        if (player != null) {
            currentGame.addPlayer(player);
            logger.info("Player %s added to game", playerName);
        } else {
            logger.warn("Player %s not found", playerName);
        }
    }

    /**
     * Remove a player from the current game.
     */
    public void removePlayerFromGame(String playerName) {
        if (currentGame == null) {
            return;
        }

        var player = playerManager.getPlayerByName(playerName);
        if (player != null) {
            currentGame.removePlayer(player.getUuid());
            logger.info("Player %s removed from game", playerName);
        }
    }

    /**
     * Get the current game instance.
     */
    public GameInstance getCurrentGame() {
        return currentGame;
    }

    /**
     * Get the current game phase.
     */
    public GamePhase getCurrentPhase() {
        return stateContext != null ? stateContext.getCurrentPhase() : null;
    }

    /**
     * Check if a game is currently running.
     */
    public boolean isGameRunning() {
        return gameRunning;
    }

    /**
     * Get access to generator manager.
     */
    public GeneratorManager getGeneratorManager() {
        return generatorManager;
    }

    /**
     * Get access to hook manager.
     */
    public HookManager getHookManager() {
        return hookManager;
    }
}
