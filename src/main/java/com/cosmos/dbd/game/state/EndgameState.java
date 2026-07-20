package com.cosmos.dbd.game.state;

import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.game.GamePhase;

/**
 * ENDGAME state: Exit gates powered, collapse beginning.
 * Survivors escape or die to collapse.
 * Transitions to FINISHED when all survivors escaped/dead or collapse complete.
 */
public class EndgameState implements GameState {

    private static final long COLLAPSE_DURATION_SECONDS = 120;
    private long endgameStartTime;

    @Override
    public void onEnter(GameStateContext context) {
        endgameStartTime = System.currentTimeMillis();
        context.getLogger().info("Endgame state entered. Collapse starting...");
        // TODO: Power up exit gates
        // TODO: Start collapse damage
        // TODO: Display escape/collapse UI
    }

    @Override
    public void onExit(GameStateContext context) {
        context.getLogger().info("Endgame state exited");
    }

    @Override
    public void update(GameStateContext context) {
        long elapsed = System.currentTimeMillis() - endgameStartTime;
        long collapseMs = COLLAPSE_DURATION_SECONDS * 1000;

        // Check end conditions
        // 1. All survivors escaped
        // 2. All survivors dead
        // 3. Collapse complete (all survivors die)
        // 4. Killer closes hatch (if applicable)

        if (elapsed > collapseMs) {
            context.getLogger().info("Endgame collapse complete");
            context.setState(new FinishedState());
        }
    }

    @Override
    public void handleEvent(GameStateContext context, GameEvent event) {
        // Handle:
        // - PlayerEscapedEvent
        // - PlayerDeadEvent
    }

    @Override
    public GamePhase getPhase() {
        return GamePhase.ENDGAME;
    }
}
