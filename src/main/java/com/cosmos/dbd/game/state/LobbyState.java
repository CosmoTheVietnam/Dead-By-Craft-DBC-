package com.cosmos.dbd.game.state;

import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.game.GamePhase;
import com.cosmos.dbd.game.events.GameStartedEvent;
import com.cosmos.dbd.util.logger.GameLogger;

/**
 * LOBBY state: Waiting for players to join and ready up.
 * Transitions to COUNTDOWN when all players are ready and minimum is met.
 */
public class LobbyState implements GameState {

    private static final int MIN_PLAYERS = 5;  // 1 killer + 4 survivors
    private long lobbyStartTime;

    @Override
    public void onEnter(GameStateContext context) {
        lobbyStartTime = System.currentTimeMillis();
        context.getLogger().info("Lobby state entered. Waiting for %d players...", MIN_PLAYERS);
        // TODO: Display lobby UI to players
    }

    @Override
    public void onExit(GameStateContext context) {
        context.getLogger().info("Lobby state exited after %dms", System.currentTimeMillis() - lobbyStartTime);
    }

    @Override
    public void update(GameStateContext context) {
        // Check if we have enough players
        int playerCount = context.getGameInstance().getPlayerCount();
        if (playerCount >= MIN_PLAYERS) {
            // Auto-transition to countdown
            // In production, might wait for explicit "ready" signal
            context.setState(new CountdownState());
        }
    }

    @Override
    public void handleEvent(GameStateContext context, GameEvent event) {
        // Handle player join/leave events
        // Update UI accordingly
    }

    @Override
    public GamePhase getPhase() {
        return GamePhase.LOBBY;
    }
}
