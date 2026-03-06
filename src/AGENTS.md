# SRC DIRECTORY KNOWLEDGE BASE

**Generated:** Thu Mar 05 2026
**Commit:** Unknown (working directory)
**Branch:** Unknown

## OVERVIEW
Java source code for the K-Actor framework, organized into core and system packages.

## STRUCTURE
```
src/
└── main/
    └── java/
        └── me/kuuds/kactor/
            ├── core/      # Core Actor interfaces and base classes
            └── system/    # System-level implementations and services
```

## WHERE TO LOOK
| Task | Location | Notes |
|------|----------|-------|
| Core Interfaces | core/ | Actor, ActorRef, ActorId, ActorSystem interfaces |
| Base Implementations | core/ | AbstractActor, ActorMailbox, Dispatcher |
| System Services | system/ | DefaultActorSystem, ActorService, MessageProcessor |
| Root Actor | system/ | RootActor, RootActorCreator for system initialization |

## CONVENTIONS
- **Package Structure**: Core interfaces in `core/`, implementations in `system/`
- **Naming**: Interfaces use plain names (Actor), implementations use Default/Abstract prefixes
- **Exception Handling**: Custom exceptions like ActorNotRegisteredException, ActorException
- **Context Awareness**: ContextBasedCreator and ContextAwareActor for custom contexts

## ANTI-PATTERNS (THIS PROJECT)
- Do not couple core interfaces to system implementations
- Do not add DI container dependencies to core classes
- Do not implement Pub/Sub or request-reply patterns
- Do not add codec extensions to message handling

## UNIQUE STYLES
- **Actor Creation**: Uses ActorCreator interface with ContextBasedCreator implementation
- **Failure Strategies**: Separate InitFailureStrategy and ProcessFailureStrategy interfaces
- **Recovery**: RecoveryAware interface for actors that need recovery logic
- **Message Model**: Simple ActorMsg with headers as Map<String, String>

## NOTES
- Core package contains interfaces and abstract classes only
- System package contains concrete implementations
- Actor context is passed during instantiation, not injected via DI
- Thread pool allocation is handled at the system level per actor type