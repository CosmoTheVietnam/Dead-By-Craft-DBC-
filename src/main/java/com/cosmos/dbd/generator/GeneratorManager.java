package com.cosmos.dbd.generator;

import com.cosmos.dbd.core.Component;
import com.cosmos.dbd.core.Manager;
import com.cosmos.dbd.event.EventBus;
import com.cosmos.dbd.event.EventPriority;
import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.event.events.*;
import com.cosmos.dbd.generator.skillcheck.SkillCheck;
import com.cosmos.dbd.generator.skillcheck.SkillCheckHandler;
import com.cosmos.dbd.generator.skillcheck.SkillCheckResult;
import com.cosmos.dbd.util.logger.GameLogger;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Manages all generators on the map.
 * Handles repair progress, skill checks, and generator completion.
 */
public class GeneratorManager extends Component implements Manager {

    private final Map<Integer, Generator> generators;
    private final EventBus eventBus;
    private final SkillCheckHandler skillCheckHandler;
    private boolean initialized;

    private static final float REPAIR_SPEED = 0.5f;  // % per second
    private static final int TOTAL_GENERATORS = 7;
    private static final float SABOTAGE_PENALTY = 10.0f;  // % lost when sabotaged

    public GeneratorManager(EventBus eventBus) {
        this.eventBus = eventBus;
        this.generators = new ConcurrentHashMap<>();
        this.skillCheckHandler = new SkillCheckHandler(logger);
        this.initialized = false;
    }

    @Override
    public void initialize() throws Exception {
        try {
            generators.clear();
            initializeGenerators();
            eventBus.subscribe(this, EventPriority.NORMAL);
            initialized = true;
            logger.info("GeneratorManager initialized with %d generators", generators.size());
        } catch (Exception e) {
            logger.error("Failed to initialize GeneratorManager: %s", e.getMessage());
            throw e;
        }
    }

    @Override
    public void shutdown() {
        eventBus.unsubscribe(this);
        generators.clear();
        skillCheckHandler.clearAll();
        initialized = false;
        logger.info("GeneratorManager shutdown");
    }

    @Override
    public boolean isInitialized() {
        return initialized;
    }

    @Override
    public String[] getSubscribedEvents() {
        return new String[] {
            PlayerStateChangedEvent.TYPE,
            PlayerHealthChangedEvent.TYPE
        };
    }

    @Override
    public void onEvent(GameEvent event) {
        // Listen to player state changes to detect disconnects
    }

    /**
     * Initialize default generators.
     */
    private void initializeGenerators() {
        for (int i = 0; i < TOTAL_GENERATORS; i++) {
            GeneratorProgress progress = new GeneratorProgress(i, 0, null, System.currentTimeMillis(), false);
            Generator gen = new Generator(
                i,
                "Generator-" + i,
                GeneratorState.IDLE,
                progress,
                null
            );
            generators.put(i, gen);
        }
    }

    /**
     * Start repair on a generator.
     */
    public void startRepair(UUID playerUuid, int generatorId) {
        Generator gen = generators.get(generatorId);
        if (gen == null || !gen.canRepair()) {
            logger.warn("Cannot repair generator %d", generatorId);
            return;
        }

        Generator updated = gen
            .withState(GeneratorState.REPAIRING)
            .withRepairer(playerUuid);
        generators.put(generatorId, updated);

        eventBus.publish(new RepairStartedEvent(playerUuid, generatorId), EventPriority.NORMAL);
        logger.debug("Repair started on generator %d by player %s", generatorId, playerUuid);
    }

    /**
     * Progress repair on a generator.
     */
    public void progressRepair(UUID playerUuid, int generatorId, float deltaTime) {
        Generator gen = generators.get(generatorId);
        if (gen == null || gen.getState() != GeneratorState.REPAIRING) {
            return;
        }

        float repairAmount = REPAIR_SPEED * deltaTime;
        GeneratorProgress oldProgress = gen.getProgress();
        GeneratorProgress newProgress = oldProgress.withProgress(
            oldProgress.getProgress() + repairAmount,
            playerUuid
        );

        // Trigger skill check
        SkillCheck skillCheck = skillCheckHandler.triggerSkillCheck(playerUuid, generatorId);
        if (skillCheck != null) {
            eventBus.publish(new SkillCheckTriggeredEvent(skillCheck), EventPriority.HIGH);
        }

        Generator updated = gen.withProgress(newProgress);
        generators.put(generatorId, updated);

        // Check if generator is fully repaired
        if (newProgress.isRepaired()) {
            completeRepair(generatorId);
        }

        eventBus.publish(new RepairProgressedEvent(playerUuid, generatorId, newProgress.getProgress()), EventPriority.LOW);
    }

    /**
     * Stop repair on a generator.
     */
    public void stopRepair(int generatorId) {
        Generator gen = generators.get(generatorId);
        if (gen == null) {
            return;
        }

        Generator updated = gen
            .withState(GeneratorState.IDLE)
            .withRepairer(null);
        generators.put(generatorId, updated);

        logger.debug("Repair stopped on generator %d", generatorId);
    }

    /**
     * Complete repair on a generator.
     */
    private void completeRepair(int generatorId) {
        Generator gen = generators.get(generatorId);
        if (gen == null) {
            return;
        }

        Generator updated = gen.withState(GeneratorState.REPAIRED);
        generators.put(generatorId, updated);

        eventBus.publish(new GeneratorRepairedEvent(generatorId), EventPriority.HIGH);
        logger.info("Generator %d repaired", generatorId);

        // Check if all generators are repaired
        if (areAllGeneratorsRepaired()) {
            logger.info("All generators repaired! Opening exit gates.");
            // TODO: Trigger endgame event
        }
    }

    /**
     * Sabotage a generator (killer ability).
     */
    public void sabotageGenerator(int generatorId) {
        Generator gen = generators.get(generatorId);
        if (gen == null || gen.isRepaired()) {
            return;
        }

        // Reduce progress
        GeneratorProgress oldProgress = gen.getProgress();
        GeneratorProgress newProgress = oldProgress.withProgress(
            Math.max(0, oldProgress.getProgress() - SABOTAGE_PENALTY),
            null
        );

        Generator updated = gen.withProgress(newProgress);
        generators.put(generatorId, updated);

        logger.debug("Generator %d sabotaged, progress reduced to %.1f%%", generatorId, newProgress.getProgress());
    }

    /**
     * Handle failed skill check.
     */
    public void handleSkillCheckFailed(UUID skillCheckId, UUID playerUuid) {
        SkillCheck check = skillCheckHandler.getActiveCheck(skillCheckId);
        if (check != null) {
            skillCheckHandler.completeSkillCheck(skillCheckId, false);
            eventBus.publish(new SkillCheckFailedEvent(check.getId(), playerUuid), EventPriority.NORMAL);
            logger.debug("Skill check failed for player %s", playerUuid);
        }
    }

    /**
     * Update generators (called every tick).
     */
    public void update() {
        skillCheckHandler.updateExpiredChecks();
    }

    /**
     * Get a generator by ID.
     */
    public Generator getGenerator(int generatorId) {
        return generators.get(generatorId);
    }

    /**
     * Get all generators.
     */
    public List<Generator> getAllGenerators() {
        return new ArrayList<>(generators.values());
    }

    /**
     * Get all repaired generators.
     */
    public List<Generator> getRepairedGenerators() {
        return generators.values().stream()
            .filter(Generator::isRepaired)
            .collect(Collectors.toList());
    }

    /**
     * Get count of repaired generators.
     */
    public int getRepairedCount() {
        return (int) generators.values().stream()
            .filter(Generator::isRepaired)
            .count();
    }

    /**
     * Check if all generators are repaired.
     */
    public boolean areAllGeneratorsRepaired() {
        return getRepairedCount() == TOTAL_GENERATORS;
    }
}
