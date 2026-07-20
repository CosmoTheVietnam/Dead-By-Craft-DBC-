package com.cosmos.dbd.game.events;

import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.game.GameInstance;

import java.util.Objects;

/**
 * Fired when the game instance is ended.
 */
public class GameEndedEvent implements GameEvent {

    public static final String TYPE = "GAME_ENDED";

    private final GameInstance gameInstance;
    private final String winner;  // "KILLER", "SURVIVORS", or "MIXED"
    private final long timestamp;

    public GameEndedEvent(GameInstance gameInstance, String winner) {
        this.gameInstance = Objects.requireNonNull(gameInstance, "GameInstance cannot be null");
        this.winner = Objects.requireNonNull(winner, "Winner cannot be null");
        this.timestamp = System.currentTimeMillis();
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public long getTimestamp() {
        return timestamp;
    }

    public GameInstance getGameInstance() {
        return gameInstance;
    }

    public String getWinner() {
        return winner;
    }
}
