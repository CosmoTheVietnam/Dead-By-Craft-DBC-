# CosmosDBD - Dead By Craft

A production-quality Dead by Daylight inspired game mode for PaperMC 1.21.x

## 📋 Project Overview

CosmosDBD is an asymmetric multiplayer game mode where one player is the **Killer** (hunter) and up to 4 players are **Survivors** (hunted). The core objective is simple:
- **Survivors**: Repair 5 generators and escape
- **Killer**: Hook survivors 3 times to eliminate them

---

## ✅ COMPLETED MILESTONES

### Milestone 1-2: Foundation ✅
- **Event Bus (DefaultEventBus)** - Central pub-sub system for loose coupling
- **Configuration Manager** - YAML-based settings with validation
- **Logging System** - Unified GameLogger for all modules

### Milestone 3: Player Management ✅
- **DBDPlayer** - Immutable player data model with snapshots
- **PlayerManager** - Manages all players in game
- **Player Events** - PlayerJoined, PlayerLeft, PlayerStateChanged, etc.
- **Player States** - ALIVE, HOOKED, DYING, DEAD, ESCAPED, SPECTATING
- **Player Roles** - KILLER and SURVIVOR with colored names

### Milestone 4: Game State Machine ✅
- **GamePhase** enum - LOBBY → COUNTDOWN → PLAYING → ENDGAME → FINISHED
- **GameState** interface - Strategy pattern for each phase
- **GameStateContext** - Orchestrates state transitions
- **GameInstance** - Immutable game data holder
- **State Events** - GamePhaseChangedEvent, GameStartedEvent, GameEndedEvent

### Milestone 5: Game Manager ✅
- **GameManager** - Main orchestrator coordinating all systems
- **Game Lifecycle** - startNewGame → update (tick loop) → endGame
- **System Integration** - Manages PlayerManager, GeneratorManager, HookManager
- **Event Routing** - Subscribes to critical events for state transitions

### Milestone 6: Generator System ✅
- **Generator** - Immutable model with 7 generators on map
- **GeneratorManager** - Manages repair progress (0-100%)
- **Skill Check System** - Mini-game during repairs (~2 second window)
- **Generator Events** - RepairStarted, RepairProgressed, GeneratorRepaired, SkillCheckTriggered
- **Repair Mechanics** - ~0.5% per second, skill checks trigger randomly
- **Sabotage** - Killer can reduce progress by 10%
- **Victory Condition** - All 7 generators = exit gates open

### Milestone 7: Hook System ✅
- **Hook** - Immutable model with 16 hooks on map
- **HookManager** - Manages hooked survivors and stage progression
- **Hook Stages** - FIRST (60s) → SECOND (60s) → THIRD (death)
- **Hook Events** - PlayerHooked, PlayerUnhooked, HookStageAdvanced, PlayerDead
- **Rescue System** - Survivors can unhook teammates (~10 second rescue)
- **Death Mechanics** - 3rd hook stage = instant death

---

## 📦 Architecture

### Core Components

```
GameManager (Orchestrator)
    ├─ PlayerManager (Player tracking)
    ├─ GeneratorManager (Repair objectives)
    ├─ HookManager (Elimination mechanic)
    ├─ GameStateContext (Phase transitions)
    └─ EventBus (Central pub-sub)
```

### Event-Driven Design

All systems communicate via events, enabling:
- **Loose Coupling** - Systems don't need direct references
- **Extensibility** - New listeners can be added without modifying existing code
- **Async-Ready** - Can be extended to async event handling
- **Auditability** - All state changes trigger events

### Immutable Data Models

Key data classes use immutability for:
- **Thread Safety** - No synchronization needed for reads
- **Time Travel** - Events preserve state snapshots
- **Debuggability** - Can trace all state changes

Example: `DBDPlayer`
```java
DBDPlayer player = new DBDPlayer(uuid, "PlayerName", SURVIVOR, ALIVE, HEALTHY, 0, joinTime);
DBDPlayer updated = player.withState(HOOKED);  // Original unchanged, returns new instance
```

---

## 🎮 Game Flow

### 1. Lobby Phase (0-60s)
- Players join the game
- Roles assigned (1 Killer, 4 Survivors)
- Countdown starts

### 2. Countdown Phase (5s)
- All players loaded and ready
- Transitions to PLAYING phase

### 3. Playing Phase (Main Gameplay)
- **Survivors**: Repair generators (skill checks interrupt)
- **Killer**: Hunt survivors, hook them
- **Hooks**: 3 stages, each ~60 seconds
  - Stages 1-2: Slow bleed (survivors can rescue)
  - Stage 3: Instant death (game over for that survivor)
- **Victory**: All generators repaired → exit gates open → survivors escape

### 4. Endgame Phase
- Killer can block exit gates
- Final confrontation
- Victory determined when all survivors escape or die

### 5. Finished Phase
- Stats collected
- Game reset

---

## 📊 System Details

### Generator System

**Mechanics:**
- 7 generators must be repaired to open exit gates
- Each generator: 0% → 100% progress
- Repair speed: 0.5% per second
- Skill checks trigger randomly (~every 3 seconds)
- Killer can sabotage: -10% progress

**Skill Check:**
- 2-second window to complete
- Success: Repair continues
- Failure: Repair paused (player must re-engage)

**Events:**
- `RepairStartedEvent` - Survivor starts repair
- `RepairProgressedEvent` - Progress updated
- `GeneratorRepairedEvent` - 100% complete
- `SkillCheckTriggeredEvent` - Mini-game starts
- `SkillCheckFailedEvent` - Failed skill check

### Hook System

**Mechanics:**
- 16 hooks placed across map
- Each hook has 3 stages (120 seconds total)
- Survivors can rescue teammates during stages 1-2
- Stage 3 = automatic death

**Stage Progression:**
```
FIRST (60s)     SECOND (60s)    THIRD (instant)
├─ Can rescue   ├─ Can rescue   └─ Player dies
└─ ~50% health  └─ ~25% health
```

**Rescue:**
- ~10 second action to unhook
- Hooked player advances to next stage
- Rescuer gains no progress (must escape themselves)

**Events:**
- `PlayerHookedEvent` - Survivor placed on hook
- `PlayerUnhookedEvent` - Survivor rescued
- `HookStageAdvancedEvent` - Stage progressed
- `PlayerDeadEvent` - Player eliminated
- `RescueAttemptedEvent` - Rescue started
- `RescueCompletedEvent` - Rescue successful

---

## 🏗️ Project Structure

```
src/main/java/com/cosmos/dbd/
├── core/
│   ├── Manager.java
│   └── Component.java
├── event/
│   ├── GameEvent.java
│   ├── EventListener.java
│   ├── EventPriority.java
│   ├── EventBus.java
│   ├── DefaultEventBus.java
│   └── events/
│       ├── Player*.java (5 events)
│       ├── Generator*.java (5 events)
│       ├── Hook*.java (6 events)
│       ├── GamePhase*.java (3 events)
│       └── Config*.java (1 event)
├── config/
│   ├── Config.java
│   ├── ConfigSection.java
│   ├── DefaultConfig.java
│   ├── ConfigValidator.java
│   └── ConfigManager.java
├── player/
│   ├── DBDPlayer.java
│   ├── PlayerManager.java
│   ├── PlayerRole.java
│   ├── PlayerState.java
│   ├── PlayerHealth.java
│   └── PlayerManagerTest.java
├── game/
│   ├── GameManager.java
│   ├── GameInstance.java
│   ├── GamePhase.java
│   └── state/
│       ├── GameState.java
│       ├── GameStateContext.java
│       ├── LobbyState.java
│       ├── CountdownState.java
│       ├── PlayingState.java
│       ├── EndgameState.java
│       └── FinishedState.java
├── generator/
│   ├── GeneratorManager.java
│   ├── Generator.java
│   ├── GeneratorState.java
│   ├── GeneratorProgress.java
│   ├── skillcheck/
│   │   ├── SkillCheckHandler.java
│   │   ├── SkillCheck.java
│   │   └── SkillCheckResult.java
│   └── GeneratorManagerTest.java
├── hook/
│   ├── HookManager.java
│   ├── Hook.java
│   ├── HookStage.java
│   ├── HookState.java
│   ├── rescue/
│   │   ├── RescueManager.java
│   │   ├── Rescue.java
│   │   └── RescueState.java
│   └── HookManagerTest.java
└── util/
    └── logger/
        └── GameLogger.java
```

---

## 🔄 Main Game Loop

```java
// Pseudocode
while (gameRunning) {
    // Update game state machine
    gameStateContext.update();
    
    // Update generators (progress, skill checks)
    if (currentPhase == PLAYING || ENDGAME) {
        generatorManager.update();
    }
    
    // Update hooks (stage advancement, rescue timers)
    if (currentPhase == PLAYING || ENDGAME) {
        hookManager.update();
    }
}
```

Each tick (~50ms on Minecraft servers):
1. Check for state transitions (e.g., all generators repaired → open gates)
2. Advance generator repair progress
3. Trigger random skill checks
4. Advance hook stages for hooked survivors
5. Check for rescue completions
6. Publish relevant events

---

## 🛠️ Building

### Prerequisites
- Java 21+
- Gradle 8.x
- PaperMC 1.21.x API

### Compile
```bash
./gradlew build
```

### Run Tests
```bash
./gradlew test
```

### Output
- JAR: `build/libs/Dead-By-Craft-DBC-1.0-SNAPSHOT.jar`

---

## 📝 Design Patterns Used

| Pattern | Component | Purpose |
|---------|-----------|---------|
| **Pub-Sub** | EventBus | Decouple systems via events |
| **Strategy** | GameState | Different behaviors per phase |
| **Observer** | EventListener | React to state changes |
| **Builder** | ConfigSection | Fluent API for config |
| **Immutable** | DBDPlayer, Generator, Hook | Thread-safe data models |
| **Manager** | PlayerManager, GeneratorManager | Centralize resource management |

---

## 🎯 Next Milestones

### Milestone 8: Killer Abilities
- Sprint/Chase mechanics
- Power abilities per killer
- Attack/Hook range system
- Cooldown management

### Milestone 9: Survivor Mechanics
- Vaulting over obstacles
- Fast vs slow vaults
- Looping around obstacles
- Healing items

### Milestone 10: Map Generation
- Procedural map generation
- Obstacle placement
- Generator/Hook distribution
- Exit gate locations

### Milestone 11: Perk System
- Survivor perks
- Killer perks
- Perk effects and cooldowns
- Tier progression

### Milestone 12: UI & Scoring
- HUD for survivors/killer
- Real-time objectives display
- Post-game stats
- Ranking system

---

## 📚 Key Concepts

### Event Priority
Events are delivered to listeners in priority order:
```java
public enum EventPriority {
    HIGHEST,   // System-critical (state changes)
    HIGH,      // Important (mechanics)
    NORMAL,    // Standard (logging)
    LOW,       // Non-critical (cosmetics)
    LOWEST     // Debugging
}
```

### State Immutability
All game state is immutable. Updates create new instances:
```java
// Wrong: doesn't work, player is immutable
player.setState(HOOKED);

// Right: create new player with updated state
DBDPlayer hooked = player.withState(HOOKED);
playerManager.updatePlayer(hooked);
```

### Event Sourcing
All state changes are logged via events:
```
PlayerJoinedEvent
  → PlayerRoleAssignedEvent
    → PlayerStateChangedEvent (ALIVE → HOOKED)
      → HookStageAdvancedEvent (1st → 2nd)
        → PlayerDeadEvent
```

This allows replaying all events to reconstruct game history.

---

## 🐛 Testing

All managers include unit tests:
- `PlayerManagerTest.java` - Player CRUD, state transitions
- `GeneratorManagerTest.java` - Repair progress, skill checks
- `HookManagerTest.java` - Hooking, stages, rescues

Run with:
```bash
./gradlew test
```

---

## 📄 License

All code is part of the Dead-By-Craft project.

---

## 🤝 Contributing

- Follow immutability principles
- Publish events for all state changes
- Write unit tests for new managers
- Use descriptive event class names
- Document complex logic

---

**Last Updated:** July 20, 2026  
**Status:** MS5-MS7 Complete ✅
