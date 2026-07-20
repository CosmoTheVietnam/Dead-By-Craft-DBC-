package com.cosmos.dbd.game.events;

import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.game.GameInstance;

import java.util.Objects;

/**
 * Fired when the game instance is started.
 */
public class GameStartedEvent implements GameEvent {

    public static final String TYPE = "GAME_STARTED";

    private final GameInstance gameInstance;
    private final long timestamp;

    public GameStartedEvent(GameInstance gameInstance) {
        this.gameInstance = Objects.requireNonNull(gameInstance, "GameInstance cannot be null");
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
}
