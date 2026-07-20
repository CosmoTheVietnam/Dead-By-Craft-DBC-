package com.cosmos.dbd.generator;

import java.util.UUID;

/**
 * Represents the state of a generator repair.
 */
public class GeneratorProgress {

    private final int generatorId;
    private final float progress;  // 0.0 to 100.0
    private final UUID lastRepairBy;  // Who last repaired it
    private final long lastRepairTime;
    private final boolean repaired;

    public GeneratorProgress(
        int generatorId,
        float progress,
        UUID lastRepairBy,
        long lastRepairTime,
        boolean repaired
    ) {
        this.generatorId = generatorId;
        this.progress = Math.max(0, Math.min(100, progress));
        this.lastRepairBy = lastRepairBy;
        this.lastRepairTime = lastRepairTime;
        this.repaired = repaired || this.progress >= 100;
    }

    public int getGeneratorId() {
        return generatorId;
    }

    public float getProgress() {
        return progress;
    }

    public UUID getLastRepairBy() {
        return lastRepairBy;
    }

    public long getLastRepairTime() {
        return lastRepairTime;
    }

    public boolean isRepaired() {
        return repaired;
    }

    public long getTimeSinceLastRepair() {
        return System.currentTimeMillis() - lastRepairTime;
    }

    public GeneratorProgress withProgress(float newProgress, UUID repairBy) {
        return new GeneratorProgress(
            this.generatorId,
            newProgress,
            repairBy,
            System.currentTimeMillis(),
            newProgress >= 100
        );
    }

    @Override
    public String toString() {
        return String.format(
            "GeneratorProgress{id=%d, progress=%.1f%%, repaired=%s}",
            generatorId, progress, repaired
        );
    }
}
