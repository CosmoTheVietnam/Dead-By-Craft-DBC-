package com.cosmos.dbd.event.events;

import com.cosmos.dbd.event.GameEvent;

import java.util.Objects;
import java.util.UUID;

/**
 * Fired when a skill check is failed.
 */
public class SkillCheckFailedEvent implements GameEvent {

    public static final String TYPE = "SKILL_CHECK_FAILED";

    private final UUID skillCheckId;
    private final UUID playerUuid;
    private final long timestamp;

    public SkillCheckFailedEvent(UUID skillCheckId, UUID playerUuid) {
        this.skillCheckId = Objects.requireNonNull(skillCheckId, "SkillCheckId cannot be null");
        this.playerUuid = Objects.requireNonNull(playerUuid, "PlayerUuid cannot be null");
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

    public UUID getSkillCheckId() {
        return skillCheckId;
    }

    public UUID getPlayerUuid() {
        return playerUuid;
    }
}
