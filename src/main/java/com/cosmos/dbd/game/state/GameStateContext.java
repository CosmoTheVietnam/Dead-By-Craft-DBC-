package com.cosmos.dbd.game.state;

import com.cosmos.dbd.event.EventBus;
import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.game.GameInstance;
import com.cosmos.dbd.game.GamePhase;
import com.cosmos.dbd.game.events.GamePhaseChangedEvent;
import com.cosmos.dbd.util.logger.GameLogger;

import java.util.Objects;

/**
 * Context that holds and manages the current game state.
 * Uses the State Pattern to delegate phase-specific logic.
 */
public class GameStateContext {

    private GameState currentState;
    private final GameInstance gameInstance;
    private final EventBus eventBus;
    private final GameLogger logger;
    private long stateEnteredAt;

    public GameStateContext(GameInstance gameInstance, EventBus eventBus, GameLogger logger) {
        this.gameInstance = Objects.requireNonNull(gameInstance, "GameInstance cannot be null");
        this.eventBus = Objects.requireNonNull(eventBus, "EventBus cannot be null");
        this.logger = Objects.requireNonNull(logger, "GameLogger cannot be null");
        this.stateEnteredAt = System.currentTimeMillis();
    }

    /**
     * Set the current state and call onEnter/onExit.
     * This is the state transition method.
     */
    public void setState(GameState newState) {
        if (newState == null) {
            logger.warn("Attempted to set null state");
            return;
        }

        if (currentState != null && currentState.getPhase() == newState.getPhase()) {
            return; // Already in this state
        }

        GamePhase oldPhase = currentState != null ? currentState.getPhase() : null;
        GamePhase newPhase = newState.getPhase();

        // Exit old state
        if (currentState != null) {
            try {
                currentState.onExit(this);
            } catch (Exception e) {
                logger.error("Error exiting state %s: %s", oldPhase, e.getMessage());
            }
        }

        // Transition
        currentState = newState;
        stateEnteredAt = System.currentTimeMillis();

        // Enter new state
        try {
            currentState.onEnter(this);
        } catch (Exception e) {
            logger.error("Error entering state %s: %s", newPhase, e.getMessage());
        }

        // Publish event
        eventBus.publish(new GamePhaseChangedEvent(oldPhase, newPhase));
        logger.info("Game state transitioned: %s -> %s", oldPhase, newPhase);
    }

    /**
     * Update the current state.
     * Called every server tick.
     */
    public void update() {
        if (currentState == null) {
            return;
        }

        try {
            currentState.update(this);
        } catch (Exception e) {
            logger.error("Error updating state %s: %s", currentState.getPhase(), e.getMessage());
        }
    }

    /**
     * Handle an event in the current state.
     */
    public void handleEvent(GameEvent event) {
        if (currentState == null || event == null) {
            return;
        }

        try {
            currentState.handleEvent(this, event);
        } catch (Exception e) {
            logger.error("Error handling event %s in state %s: %s",
                event.getType(), currentState.getPhase(), e.getMessage());
        }
    }

    // Getters

    public GameState getCurrentState() {
        return currentState;
    }

    public GamePhase getCurrentPhase() {
        return currentState != null ? currentState.getPhase() : null;
    }

    public GameInstance getGameInstance() {
        return gameInstance;
    }

    public EventBus getEventBus() {
        return eventBus;
    }

    public GameLogger getLogger() {
        return logger;
    }

    public long getStateEnteredAt() {
        return stateEnteredAt;
    }

    public long getStateDuration() {
        return System.currentTimeMillis() - stateEnteredAt;
    }

    public boolean isInPhase(GamePhase phase) {
        return getCurrentPhase() == phase;
    }
}
