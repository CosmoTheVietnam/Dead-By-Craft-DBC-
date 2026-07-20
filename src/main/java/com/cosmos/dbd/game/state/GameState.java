package com.cosmos.dbd.game.state;

import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.game.GamePhase;

/**
 * Base interface for game states.
 * Implements the State Pattern for managing game phases.
 */
public interface GameState {

    /**
     * Called when this state is entered.
     * Setup phase-specific logic, timers, etc.
     */
    void onEnter(GameStateContext context);

    /**
     * Called when this state is exited.
     * Cleanup phase-specific logic, cancel timers, etc.
     */
    void onExit(GameStateContext context);

    /**
     * Called every server tick (20 times per second).
     * Update phase logic, check for state transitions.
     */
    void update(GameStateContext context);

    /**
     * Called when an event occurs.
     * Handle events relevant to this phase.
     * May trigger state transitions.
     */
    void handleEvent(GameStateContext context, GameEvent event);

    /**
     * Get the game phase this state represents.
     */
    GamePhase getPhase();
}
