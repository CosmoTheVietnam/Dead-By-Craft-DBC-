package com.cosmos.dbd.game.state;

import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.game.GamePhase;
import com.cosmos.dbd.game.events.GameEndedEvent;

/**
 * FINISHED state: Match complete, showing results.
 * Calculates stats, displays final scores.
 * Players can return to lobby or leave.
 */
public class FinishedState implements GameState {

    private static final long RESULTS_DISPLAY_SECONDS = 30;
    private long finishedStartTime;

    @Override
    public void onEnter(GameStateContext context) {
        finishedStartTime = System.currentTimeMillis();
        context.getGameInstance().end();
        context.getLogger().info("Finished state entered. Calculating results...");
        
        // Publish game ended event
        context.getEventBus().publish(new GameEndedEvent(
            context.getGameInstance(),
            calculateWinner(context)
        ));
        
        // TODO: Calculate and display statistics
        // TODO: Show results screen
    }

    @Override
    public void onExit(GameStateContext context) {
        context.getLogger().info("Finished state exited");
    }

    @Override
    public void update(GameStateContext context) {
        long elapsed = System.currentTimeMillis() - finishedStartTime;
        long displayDurationMs = RESULTS_DISPLAY_SECONDS * 1000;

        // Auto-return to lobby after displaying results
        if (elapsed > displayDurationMs) {
            context.getLogger().info("Results display complete, returning to lobby");
            context.setState(new LobbyState());
        }
    }

    @Override
    public void handleEvent(GameStateContext context, GameEvent event) {
        // Handle player leave events during results
    }

    @Override
    public GamePhase getPhase() {
        return GamePhase.FINISHED;
    }

    /**
     * Determine the winner(s) based on escape status.
     */
    private String calculateWinner(GameStateContext context) {
        long survivors = context.getGameInstance().getSurvivors().stream()
            .filter(s -> s.getState().equals(s.getState().ESCAPED) || s.getState().equals(s.getState().ESCAPED))
            .count();

        if (survivors >= 2) {
            return "SURVIVORS";
        } else if (survivors == 0) {
            return "KILLER";
        } else {
            return "MIXED";
        }
    }
}
