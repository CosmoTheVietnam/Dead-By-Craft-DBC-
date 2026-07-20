package com.cosmos.dbd.event.events;

import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.generator.skillcheck.SkillCheck;

import java.util.Objects;

/**
 * Fired when a skill check is triggered during generator repair.
 */
public class SkillCheckTriggeredEvent implements GameEvent {

    public static final String TYPE = "SKILL_CHECK_TRIGGERED";

    private final SkillCheck skillCheck;
    private final long timestamp;

    public SkillCheckTriggeredEvent(SkillCheck skillCheck) {
        this.skillCheck = Objects.requireNonNull(skillCheck, "SkillCheck cannot be null");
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

    public SkillCheck getSkillCheck() {
        return skillCheck;
    }
}
