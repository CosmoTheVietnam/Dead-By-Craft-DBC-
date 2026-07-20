package com.cosmos.dbd.player;

import com.cosmos.dbd.event.DefaultEventBus;
import com.cosmos.dbd.event.EventBus;
import com.cosmos.dbd.event.EventListener;
import com.cosmos.dbd.event.GameEvent;
import com.cosmos.dbd.event.events.*;
import com.cosmos.dbd.util.logger.GameLogger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PlayerManager.
 */
public class PlayerManagerTest {

    private EventBus eventBus;
    private PlayerManager playerManager;
    private GameLogger gameLogger;
    private TestEventListener testListener;

    @BeforeEach
    public void setup() throws Exception {
        gameLogger = new GameLogger(Logger.getLogger("test"));
        eventBus = new DefaultEventBus(gameLogger);
        eventBus.initialize();
        
        playerManager = new PlayerManager(eventBus);
        playerManager.initialize();
        
        testListener = new TestEventListener();
        eventBus.subscribe(testListener);
    }

    @Test
    public void testPlayerCreation() {
        UUID uuid = UUID.randomUUID();
        DBDPlayer player = new DBDPlayer(
            uuid,
            "TestPlayer",
            PlayerRole.SURVIVOR,
            PlayerState.ALIVE,
            PlayerHealth.HEALTHY,
            0,
            System.currentTimeMillis()
        );

        assertEquals(uuid, player.getUuid());
        assertEquals("TestPlayer", player.getName());
        assertEquals(PlayerRole.SURVIVOR, player.getRole());
        assertEquals(PlayerState.ALIVE, player.getState());
        assertEquals(PlayerHealth.HEALTHY, player.getHealth());
        assertEquals(0, player.getHookCount());
        assertTrue(player.isSurvivor());
        assertFalse(player.isKiller());
    }

    @Test
    public void testPlayerImmutability() {
        UUID uuid = UUID.randomUUID();
        DBDPlayer player = new DBDPlayer(
            uuid,
            "TestPlayer",
            PlayerRole.SURVIVOR,
            PlayerState.ALIVE,
            PlayerHealth.HEALTHY,
            0,
            System.currentTimeMillis()
        );

        DBDPlayer updated = player.withState(PlayerState.HOOKED);

        // Original unchanged
        assertEquals(PlayerState.ALIVE, player.getState());
        // New player updated
        assertEquals(PlayerState.HOOKED, updated.getState());
        // Same UUID
        assertEquals(player.getUuid(), updated.getUuid());
    }

    @Test
    public void testAssignRole() throws Exception {
        UUID uuid = UUID.randomUUID();
        DBDPlayer player = new DBDPlayer(
            uuid,
            "TestPlayer",
            PlayerRole.SURVIVOR,
            PlayerState.ALIVE,
            PlayerHealth.HEALTHY,
            0,
            System.currentTimeMillis()
        );

        playerManager.players.put(uuid, player);
        playerManager.assignRole(uuid, PlayerRole.KILLER);

        DBDPlayer updated = playerManager.getPlayer(uuid);
        assertEquals(PlayerRole.KILLER, updated.getRole());

        // Check event was published
        assertTrue(testListener.hasEvent(PlayerRoleAssignedEvent.TYPE));
    }

    @Test
    public void testChangeState() throws Exception {
        UUID uuid = UUID.randomUUID();
        DBDPlayer player = new DBDPlayer(
            uuid,
            "TestPlayer",
            PlayerRole.SURVIVOR,
            PlayerState.ALIVE,
            PlayerHealth.HEALTHY,
            0,
            System.currentTimeMillis()
        );

        playerManager.players.put(uuid, player);
        playerManager.changeState(uuid, PlayerState.HOOKED);

        DBDPlayer updated = playerManager.getPlayer(uuid);
        assertEquals(PlayerState.HOOKED, updated.getState());

        // Check event was published
        assertTrue(testListener.hasEvent(PlayerStateChangedEvent.TYPE));
    }

    @Test
    public void testChangeHealth() throws Exception {
        UUID uuid = UUID.randomUUID();
        DBDPlayer player = new DBDPlayer(
            uuid,
            "TestPlayer",
            PlayerRole.SURVIVOR,
            PlayerState.ALIVE,
            PlayerHealth.HEALTHY,
            0,
            System.currentTimeMillis()
        );

        playerManager.players.put(uuid, player);
        playerManager.changeHealth(uuid, PlayerHealth.INJURED);

        DBDPlayer updated = playerManager.getPlayer(uuid);
        assertEquals(PlayerHealth.INJURED, updated.getHealth());

        // Check event was published
        assertTrue(testListener.hasEvent(PlayerHealthChangedEvent.TYPE));
    }

    @Test
    public void testIncrementHookCount() {
        UUID uuid = UUID.randomUUID();
        DBDPlayer player = new DBDPlayer(
            uuid,
            "TestPlayer",
            PlayerRole.SURVIVOR,
            PlayerState.ALIVE,
            PlayerHealth.HEALTHY,
            0,
            System.currentTimeMillis()
        );

        playerManager.players.put(uuid, player);
        playerManager.incrementHookCount(uuid);
        playerManager.incrementHookCount(uuid);

        DBDPlayer updated = playerManager.getPlayer(uuid);
        assertEquals(2, updated.getHookCount());
    }

    @Test
    public void testGetSurvivors() {
        UUID survivor1 = UUID.randomUUID();
        UUID survivor2 = UUID.randomUUID();
        UUID killer = UUID.randomUUID();

        playerManager.players.put(survivor1, new DBDPlayer(
            survivor1, "Survivor1", PlayerRole.SURVIVOR, PlayerState.ALIVE, PlayerHealth.HEALTHY, 0, System.currentTimeMillis()
        ));
        playerManager.players.put(survivor2, new DBDPlayer(
            survivor2, "Survivor2", PlayerRole.SURVIVOR, PlayerState.ALIVE, PlayerHealth.HEALTHY, 0, System.currentTimeMillis()
        ));
        playerManager.players.put(killer, new DBDPlayer(
            killer, "Killer", PlayerRole.KILLER, PlayerState.ALIVE, PlayerHealth.HEALTHY, 0, System.currentTimeMillis()
        ));

        assertEquals(2, playerManager.getSurvivors().size());
        assertEquals(1, playerManager.getPlayerCount() - playerManager.getSurvivors().size());
    }

    @Test
    public void testGetKiller() {
        UUID killer = UUID.randomUUID();
        DBDPlayer killerPlayer = new DBDPlayer(
            killer, "Killer", PlayerRole.KILLER, PlayerState.ALIVE, PlayerHealth.HEALTHY, 0, System.currentTimeMillis()
        );

        playerManager.players.put(killer, killerPlayer);

        DBDPlayer retrieved = playerManager.getKiller();
        assertNotNull(retrieved);
        assertEquals(killer, retrieved.getUuid());
    }

    /**
     * Test helper to capture events.
     */
    private static class TestEventListener implements EventListener {
        private final List<String> receivedEvents = new ArrayList<>();

        @Override
        public void onEvent(GameEvent event) {
            receivedEvents.add(event.getType());
        }

        @Override
        public String[] getSubscribedEvents() {
            return new String[] {
                PlayerJoinedEvent.TYPE,
                PlayerLeftEvent.TYPE,
                PlayerStateChangedEvent.TYPE,
                PlayerRoleAssignedEvent.TYPE,
                PlayerHealthChangedEvent.TYPE
            };
        }

        boolean hasEvent(String eventType) {
            return receivedEvents.contains(eventType);
        }
    }
}
