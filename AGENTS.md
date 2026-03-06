# K-ACTOR PROJECT KNOWLEDGE BASE

**Generated:** Thu Mar 05 2026
**Commit:** Unknown (working directory)
**Branch:** Unknown

## OVERVIEW
K-Actor is a single-process concurrent task execution framework implementing the Actor model. It provides process-local message passing without Pub/Sub or request-reply patterns, inspired by ThingsBoard's Actor implementation but with independent data models.

## STRUCTURE
```
k-actor/
├── docs/           # Documentation (requirements, design)
├── src/            # Java source code (core framework)
├── pom.xml         # Maven build configuration
└── README.md       # Project overview
```

## WHERE TO LOOK
| Task | Location | Notes |
|------|----------|-------|
| Requirements | docs/actor-framework-requirements.md | Core requirements and constraints |
| Core API | src/main/java/me/kuuds/kactor/core/ | Actor, ActorRef, ActorId, ActorSystem |
| System Implementation | src/main/java/me/kuuds/kactor/system/ | RootActor, MessageProcessor, ActorService |
| Build Configuration | pom.xml | Maven dependencies and build settings |

## CODE MAP
| Symbol | Type | Location | Role |
|--------|------|----------|------|
| Actor | Interface | core/Actor.java | Main actor interface with lifecycle methods |
| ActorRef | Interface | core/ActorRef.java | Reference for sending messages to actors |
| ActorId | Interface | core/ActorId.java | Unique actor identifier |
| ActorSystem | Interface | core/ActorSystem.java | Main entry point for actor system |
| AbstractActor | Class | core/AbstractActor.java | Base implementation for actors |
| DefaultActorSystem | Class | system/DefaultActorSystem.java | Default actor system implementation |

## CONVENTIONS
- **No DI Container**: Framework doesn't integrate with dependency injection containers
- **Custom Context**: ActorContext is abstract/base class, users provide custom implementations
- **Message Model**: Headers use Map<String, String> with JSON serialization
- **No Codec SPI**: No built-in message encoding/decoding extension points
- **Java 11**: Target compatibility based on pom.xml

## ANTI-PATTERNS (THIS PROJECT)
- Do not couple to ThingsBoard data/message definitions
- Do not copy ThingsBoard specific data structures
- Do not integrate DI containers into core framework
- Do not implement Pub/Sub or send/reply messaging patterns
- Do not provide built-in codec extensions

## UNIQUE STYLES
- Actor lifecycle includes start, stop, onMessage, onTimer hooks
- Mailbox strategies support bounded/unbounded queues with discard/block policies
- Thread pool allocation per actor type (same type shares pool)
- Supervision strategy references ThingsBoard approach but with independent implementation

## COMMANDS
```bash
# Build project
mvn clean compile

# Run tests
mvn test

# Package
mvn package
```

## NOTES
- MVP focuses on single-process actor execution with basic message passing
- DeliveryOptions exist as placeholders but concrete semantics need clarification
- Performance targets and reliability guarantees are pending clarification
- Documentation is minimal - only requirements draft exists currently