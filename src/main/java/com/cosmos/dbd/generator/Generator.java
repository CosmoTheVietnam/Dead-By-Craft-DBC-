package com.cosmos.dbd.generator;

import java.util.Objects;
import java.util.UUID;

/**
 * Immutable representation of a generator.
 */
public class Generator {

    private final int id;
    private final String name;
    private final GeneratorState state;
    private final GeneratorProgress progress;
    private final UUID currentRepairerUuid;  // Who's repairing it

    public Generator(
        int id,
        String name,
        GeneratorState state,
        GeneratorProgress progress,
        UUID currentRepairerUuid
    ) {
        this.id = id;
        this.name = Objects.requireNonNull(name, "Name cannot be null");
        this.state = Objects.requireNonNull(state, "State cannot be null");
        this.progress = Objects.requireNonNull(progress, "Progress cannot be null");
        this.currentRepairerUuid = currentRepairerUuid;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public GeneratorState getState() {
        return state;
    }

    public GeneratorProgress getProgress() {
        return progress;
    }

    public UUID getCurrentRepairerUuid() {
        return currentRepairerUuid;
    }

    public boolean isBusy() {
        return state == GeneratorState.REPAIRING || state == GeneratorState.BLOCKED;
    }

    public boolean canRepair() {
        return state == GeneratorState.IDLE && progress.getProgress() < 100;
    }

    public boolean isRepaired() {
        return state == GeneratorState.REPAIRED || progress.isRepaired();
    }

    public Generator withState(GeneratorState newState) {
        return new Generator(this.id, this.name, newState, this.progress, this.currentRepairerUuid);
    }

    public Generator withProgress(GeneratorProgress newProgress) {
        return new Generator(this.id, this.name, this.state, newProgress, this.currentRepairerUuid);
    }

    public Generator withRepairer(UUID repairerUuid) {
        return new Generator(this.id, this.name, this.state, this.progress, repairerUuid);
    }

    @Override
    public String toString() {
        return String.format(
            "Generator{id=%d, name=%s, state=%s, progress=%.1f%%}",
            id, name, state, progress.getProgress()
        );
    }
}
