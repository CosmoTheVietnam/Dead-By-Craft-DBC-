package com.cosmos.dbd.generator.skillcheck;

/**
 * Enum representing skill check outcomes.
 */
public enum SkillCheckResult {
    SUCCESS("Success", true),      // Completed in time
    FAILED("Failed", false);       // Ran out of time or clicked wrong

    private final String displayName;
    private final boolean success;

    SkillCheckResult(String displayName, boolean success) {
        this.displayName = displayName;
        this.success = success;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isSuccess() {
        return success;
    }
}
