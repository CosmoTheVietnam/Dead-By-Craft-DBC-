package com.cosmos.dbd.game.state;

import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.game.GamePhase;

/**
 * PLAYING state: Active gameplay.
 * Handles generator repairs, hook interactions, player deaths.
 * Transitions to ENDGAME when objectives are complete.
 */
public class PlayingState implements GameState {

    private static final long MATCH_TIMEOUT_MINUTES = 30;
    private long matchStartTime;

    @Override
    public void onEnter(GameStateContext context) {
        matchStartTime = System.currentTimeMillis();
        context.getLogger().info("Playing state entered. Match started.");
        // TODO: Initialize generators, hooks, etc.
        // TODO: Enable killer abilities
        // TODO: Display game UI
    }

    @Override
    public void onExit(GameStateContext context) {
        context.getLogger().info("Playing state exited after %dms", System.currentTimeMillis() - matchStartTime);
    }

    @Override
    public void update(GameStateContext context) {
        long elapsed = System.currentTimeMillis() - matchStartTime;
        long timeoutMs = MATCH_TIMEOUT_MINUTES * 60 * 1000;

        // Check for end conditions
        // 1. All generators repaired
        // 2. All survivors dead/escaped
        // 3. Match timeout
        // 4. Manual end

        if (elapsed > timeoutMs) {
            context.getLogger().info("Match timeout reached");
            context.setState(new EndgameState());
        }
    }

    @Override
    public void handleEvent(GameStateContext context, GameEvent event) {
        // Handle:
        // - GeneratorRepairedEvent
        // - PlayerHookedEvent
        // - PlayerDeadEvent
        // - PlayerHealthChangedEvent
    }

    @Override
    public GamePhase getPhase() {
        return GamePhase.PLAYING;
    }
}
