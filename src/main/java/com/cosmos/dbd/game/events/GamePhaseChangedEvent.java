package com.cosmos.dbd.game.events;

import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.game.GamePhase;

import java.util.Objects;

/**
 * Fired when the game phase changes.
 */
public class GamePhaseChangedEvent implements GameEvent {

    public static final String TYPE = "GAME_PHASE_CHANGED";

    private final GamePhase oldPhase;
    private final GamePhase newPhase;
    private final long timestamp;

    public GamePhaseChangedEvent(GamePhase oldPhase, GamePhase newPhase) {
        this.oldPhase = oldPhase;  // Can be null if first transition
        this.newPhase = Objects.requireNonNull(newPhase, "New phase cannot be null");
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

    public GamePhase getOldPhase() {
        return oldPhase;
    }

    public GamePhase getNewPhase() {
        return newPhase;
    }
}
