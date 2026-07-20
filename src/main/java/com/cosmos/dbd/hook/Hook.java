package com.cosmos.dbd.hook;

import com.cosmos.dbd.player.DBDPlayer;

import java.util.Objects;
import java.util.UUID;

/**
 * Immutable representation of a hook.
 */
public class Hook {

    private final int id;
    private final String name;
    private final HookState state;
    private final DBDPlayer hookedPlayer;  // Null if empty
    private final HookStage currentStage;  // Current hook stage
    private final long hookedAt;  // When player was hooked

    public Hook(
        int id,
        String name,
        HookState state,
        DBDPlayer hookedPlayer,
        HookStage currentStage,
        long hookedAt
    ) {
        this.id = id;
        this.name = Objects.requireNonNull(name, "Name cannot be null");
        this.state = Objects.requireNonNull(state, "State cannot be null");
        this.hookedPlayer = hookedPlayer;
        this.currentStage = currentStage != null ? currentStage : HookStage.FIRST;
        this.hookedAt = hookedAt;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public HookState getState() {
        return state;
    }

    public DBDPlayer getHookedPlayer() {
        return hookedPlayer;
    }

    public HookStage getCurrentStage() {
        return currentStage;
    }

    public long getHookedAt() {
        return hookedAt;
    }

    public boolean isEmpty() {
        return state.isEmpty();
    }

    public boolean isOccupied() {
        return !isEmpty();
    }

    public long getTimeOnHook() {
        if (hookedAt == 0) return 0;
        return System.currentTimeMillis() - hookedAt;
    }

    public Hook withPlayer(DBDPlayer player) {
        return new Hook(
            this.id,
            this.name,
            player == null ? HookState.EMPTY : HookState.OCCUPIED,
            player,
            this.currentStage,
            player != null ? System.currentTimeMillis() : 0
        );
    }

    public Hook withStage(HookStage newStage) {
        return new Hook(
            this.id,
            this.name,
            this.state,
            this.hookedPlayer,
            newStage,
            this.hookedAt
        );
    }

    @Override
    public String toString() {
        return String.format(
            "Hook{id=%d, name=%s, state=%s, occupied=%s, stage=%s}",
            id, name, state, isOccupied(), currentStage
        );
    }
}
