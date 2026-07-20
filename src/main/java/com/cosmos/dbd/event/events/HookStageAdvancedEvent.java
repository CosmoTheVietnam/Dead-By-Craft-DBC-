package com.cosmos.dbd.event.events;

import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.hook.HookStage;

import java.util.Objects;

/**
 * Fired when a hook stage advances.
 */
public class HookStageAdvancedEvent implements GameEvent {

    public static final String TYPE = "HOOK_STAGE_ADVANCED";

    private final int hookId;
    private final HookStage newStage;
    private final long timestamp;

    public HookStageAdvancedEvent(int hookId, HookStage newStage) {
        this.hookId = hookId;
        this.newStage = Objects.requireNonNull(newStage, "NewStage cannot be null");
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

    public int getHookId() {
        return hookId;
    }

    public HookStage getNewStage() {
        return newStage;
    }
}
