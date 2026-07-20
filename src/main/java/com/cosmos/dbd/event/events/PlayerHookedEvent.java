package com.cosmos.dbd.event.events;

import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.hook.HookStage;

import java.util.Objects;

/**
 * Fired when a player is hooked.
 */
public class PlayerHookedEvent implements GameEvent {

    public static final String TYPE = "PLAYER_HOOKED";

    private final java.util.UUID playerUuid;
    private final int hookId;
    private final HookStage initialStage;
    private final long timestamp;

    public PlayerHookedEvent(java.util.UUID playerUuid, int hookId, HookStage initialStage) {
        this.playerUuid = Objects.requireNonNull(playerUuid, "PlayerUuid cannot be null");
        this.hookId = hookId;
        this.initialStage = Objects.requireNonNull(initialStage, "InitialStage cannot be null");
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

    public java.util.UUID getPlayerUuid() {
        return playerUuid;
    }

    public int getHookId() {
        return hookId;
    }

    public HookStage getInitialStage() {
        return initialStage;
    }
}
