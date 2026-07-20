# CosmosDBD - Dead By Craft

A production-quality Dead by Daylight inspired game mode for PaperMC 1.21.x

## Architecture

### Milestone 2: Event Bus & Configuration System

**Event Bus (DefaultEventBus)**
- Central pub-sub system for loose coupling
- Priority-based listener notification (HIGHEST to LOWEST)
- Thread-safe operations
- Synchronous event delivery

**Configuration Manager (ConfigManager)**
- YAML-based configuration loading
- Typed access to settings (int, string, boolean, double, etc.)
- Configuration sections for feature-specific settings
- Configuration validation
- Runtime reload support

## Building

```bash
./gradlew build
```

## Project Structure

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
│       └── ConfigReloadedEvent.java
├── config/
│   ├── Config.java
│   ├── ConfigSection.java
│   ├── DefaultConfig.java
│   ├── ConfigValidator.java
│   └── ConfigManager.java
└── util/
    └── logger/
        └── GameLogger.java
```

## Next Steps

- Milestone 3: Player Management System
- Milestone 4: Game State Machine
- Milestone 5: Generator System
- Milestone 6: Hook System
