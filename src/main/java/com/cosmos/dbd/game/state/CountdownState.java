package com.cosmos.dbd.game.state;

import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.game.GamePhase;

/**
 * COUNTDOWN state: Preparing to start the game.
 * Displays countdown to all players.
 * Transitions to PLAYING when countdown completes.
 */
public class CountdownState implements GameState {

    private static final int COUNTDOWN_SECONDS = 30;
    private long countdownStartTime;
    private int lastSecondAnnounced;

    @Override
    public void onEnter(GameStateContext context) {
        countdownStartTime = System.currentTimeMillis();
        lastSecondAnnounced = COUNTDOWN_SECONDS;
        context.getLogger().info("Countdown state entered. Starting in %d seconds...", COUNTDOWN_SECONDS);
        context.getGameInstance().start();
        // TODO: Display countdown timer to players
    }

    @Override
    public void onExit(GameStateContext context) {
        context.getLogger().info("Countdown completed");
    }

    @Override
    public void update(GameStateContext context) {
        long elapsed = System.currentTimeMillis() - countdownStartTime;
        int remaining = COUNTDOWN_SECONDS - (int) (elapsed / 1000);

        // Announce countdown milestones (10s, 5s, 3s, 2s, 1s)
        if (remaining > 0 && remaining < lastSecondAnnounced) {
            if (remaining <= 5 || remaining == 10) {
                context.getLogger().info("Game starting in %d seconds...", remaining);
                lastSecondAnnounced = remaining;
                // TODO: Send countdown message to players
            }
        }

        // Countdown complete
        if (remaining <= 0) {
            context.setState(new PlayingState());
        }
    }

    @Override
    public void handleEvent(GameStateContext context, GameEvent event) {
        // Could allow cancellation if player leaves during countdown
    }

    @Override
    public GamePhase getPhase() {
        return GamePhase.COUNTDOWN;
    }
}
