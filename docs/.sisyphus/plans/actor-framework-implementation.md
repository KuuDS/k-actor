# Actor Framework Implementation Plan

## TL;DR

> **Quick Summary**: Implement a single-process concurrent task execution framework following the Actor model, based on the requirements document. The framework will provide process-local message passing without Pub/Sub or request-reply patterns, with TDD-driven development.
> 
> **Deliverables**: 
> - Core interfaces: Actor, ActorRef, ActorId, ActorSystem, ActorContext
> - Message model: ActorMessage<T>, DeliveryOptions with timeout and priority
> - System implementations: DefaultActorSystem, mailbox strategies, thread pool management
> - Supervision strategies: basic restart/stop error handling
> - Complete test suite with 100% TDD coverage
> 
> **Estimated Effort**: Large
> **Parallel Execution**: YES - 4 waves
> **Critical Path**: Core interfaces → Message model → System implementation → Supervision

---

## Context

### Original Request
Implement the actor framework based on the requirements document at `docs/actor-framework-requirements.md`, covering the full MVP scope with TDD approach.

### Interview Summary
**Key Discussions**:
- Confirmed TDD approach for all implementation tasks
- Java 17 target compatibility (keeping current pom.xml)
- Full MVP scope implementation including all items from section 7
- Mailbox strategy: discard oldest messages on overflow
- DeliveryOptions: include timeout and priority fields
- Supervision: implement basic restart/stop strategies

**Research Findings**:
- Project has Maven structure with Java 17 configured
- No existing implementation code - starting from scratch
- AGENTS.md files provide clear conventions and anti-patterns
- Need to add JUnit 5 test dependencies to pom.xml

### Metis Review
**Identified Gaps** (addressed):
- Test infrastructure setup needed before TDD can begin
- Clear package structure boundaries between core interfaces and system implementations
- Specific mailbox implementation details for discard-oldest strategy
- Thread pool configuration and management approach

---

## Work Objectives

### Core Objective
Implement a complete, production-ready Actor framework that enables single-process concurrent task execution with proper message passing, lifecycle management, and error handling.

### Concrete Deliverables
- `src/main/java/me/kuuds/kactor/core/` package with all core interfaces
- `src/main/java/me/kuuds/kactor/system/` package with all system implementations
- `src/test/java/me/kuuds/kactor/` package with comprehensive test suite
- Updated `pom.xml` with JUnit 5 test dependencies
- All functionality covered by TDD tests with RED-GREEN-REFACTOR workflow

### Definition of Done
- [ ] `mvn clean compile` passes without errors
- [ ] `mvn test` passes with 100% test success rate
- [ ] All core requirements from section 7 of requirements document are implemented
- [ ] Code follows conventions outlined in AGENTS.md files
- [ ] No coupling to ThingsBoard data/message definitions

### Must Have
- Actor lifecycle hooks: start, stop, onMessage, onTimer
- ActorId interface with UUID and String implementations
- ActorRef for message delivery without exposing Actor instances
- Message model with headers (Map<String, String>) using JSON serialization
- DeliveryOptions with timeout and priority fields
- Mailbox strategies supporting bounded/unbounded queues with discard-oldest policy
- Thread pool allocation per actor type (same type shares pool)
- Basic supervision strategies for error handling (restart/stop)
- TDD test coverage for all public APIs

### Must NOT Have (Guardrails)
- No Pub/Sub or send/reply messaging patterns
- No DI container integration in core framework
- No codec extensions or message encoding/decoding SPI
- No coupling to ThingsBoard specific data structures
- No Java 11 compatibility compromises (use Java 17 features freely)

---

## Verification Strategy (MANDATORY)

> **ZERO HUMAN INTERVENTION** — ALL verification is agent-executed. No exceptions.
> Acceptance criteria requiring "user manually tests/confirms" are FORBIDDEN.

### Test Decision
- **Infrastructure exists**: NO (needs setup)
- **Automated tests**: TDD (tests first, then implementation)
- **Framework**: JUnit 5 with Mockito for mocking
- **If TDD**: Each task follows RED (failing test) → GREEN (minimal impl) → REFACTOR

### QA Policy
Every task MUST include agent-executed QA scenarios (see TODO template below).
Evidence saved to `.sisyphus/evidence/task-{N}-{scenario-slug}.{ext}`.

- **Library/Module**: Use Bash (mvn) — Compile, run tests, verify output
- **API/Backend**: Use Bash (mvn test) — Run specific test classes, assert results

---

## Execution Strategy

### Parallel Execution Waves

> Maximize throughput by grouping independent tasks into parallel waves.
> Each wave completes before the next begins.
> Target: 5-8 tasks per wave. Fewer than 3 per wave (except final) = under-splitting.

```
Wave 1 (Start Immediately — foundation + scaffolding):
├── Task 1: Add JUnit 5 test dependencies to pom.xml [quick]
├── Task 2: Create core package structure and ActorId interface [quick]
├── Task 3: Create ActorRef interface [quick]
├── Task 4: Create Actor interface with lifecycle hooks [quick]
├── Task 5: Create ActorContext interface [quick]
├── Task 6: Create ActorSystem interface [quick]
└── Task 7: Create ActorMessage and DeliveryOptions interfaces [quick]

Wave 2 (After Wave 1 — message model + basic implementations):
├── Task 8: Implement ActorId default implementations (UUID/String) [unspecified-high]
├── Task 9: Implement ActorMessage with JSON header serialization [unspecified-high]
├── Task 10: Implement DeliveryOptions with timeout and priority [unspecified-high]
├── Task 11: Create AbstractActor base class [unspecified-high]
├── Task 12: Implement basic mailbox strategies [unspecified-high]
├── Task 13: Create ActorException hierarchy [quick]
└── Task 14: Create failure strategy interfaces [quick]

Wave 3 (After Wave 2 — system implementation):
├── Task 15: Implement DefaultActorSystem with thread pool management [deep]
├── Task 16: Implement MessageProcessor for message dispatching [deep]
├── Task 17: Implement ActorService for actor lifecycle management [deep]
├── Task 18: Implement supervision strategies (restart/stop) [deep]
├── Task 19: Implement RootActor and system initialization [deep]
└── Task 20: Implement timer/scheduling functionality [unspecified-high]

Wave 4 (After Wave 3 — integration + testing):
├── Task 21: Integration tests for end-to-end message flow [deep]
├── Task 22: Performance and concurrency tests [deep]
├── Task 23: Error handling and supervision tests [deep]
├── Task 24: Documentation and examples [writing]
└── Task 25: Final verification and cleanup [git]

Wave FINAL (After ALL tasks — independent review, 4 parallel):
├── Task F1: Plan compliance audit (oracle)
├── Task F2: Code quality review (unspecified-high)
├── Task F3: Real manual QA (unspecified-high)
└── Task F4: Scope fidelity check (deep)

Critical Path: Task 1 → Task 2 → Task 8 → Task 15 → Task 21 → F1-F4
Parallel Speedup: ~70% faster than sequential
Max Concurrent: 7 (Waves 1 & 2)
```

### Dependency Matrix (abbreviated — show ALL tasks in your generated plan)

- **1-7**: — — 8-25, 1
- **8**: 2 — 15, 3
- **9**: 7 — 15, 3
- **10**: 7 — 15, 3
- **11**: 4, 5 — 15, 3
- **12**: 7 — 15, 3
- **13**: 4 — 18, 3
- **14**: 4 — 18, 3
- **15**: 1-14 — 16-20, 4
- **16**: 15 — 21, 4
- **17**: 15 — 21, 4
- **18**: 13-15 — 23, 4
- **19**: 15 — 21, 4
- **20**: 4, 15 — 21, 4
- **21**: 16-20 — 24, 5
- **22**: 15 — 24, 5
- **23**: 18 — 24, 5
- **24**: 21-23 — 25, 5
- **25**: 21-24 — FINAL, 5

> This is abbreviated for reference. YOUR generated plan must include the FULL matrix for ALL tasks.

### Agent Dispatch Summary

- **1**: **7** — T1 → `quick`, T2-T7 → `quick`
- **2**: **7** — T8-T12 → `unspecified-high`, T13-T14 → `quick`
- **3**: **6** — T15-T19 → `deep`, T20 → `unspecified-high`
- **4**: **5** — T21-T23 → `deep`, T24 → `writing`, T25 → `git`
- **FINAL**: **4** — F1 → `oracle`, F2 → `unspecified-high`, F3 → `unspecified-high`, F4 → `deep`

---

## TODOs

> Implementation + Test = ONE Task. Never separate.
> EVERY task MUST have: Recommended Agent Profile + Parallelization info + QA Scenarios.
> **A task WITHOUT QA Scenarios is INCOMPLETE. No exceptions.**

- [x] 1. Add JUnit 5 test dependencies to pom.xml

  **What to do**:
  - Add JUnit 5 Jupiter API and Engine dependencies to pom.xml
  - Add Mockito for mocking in tests
  - Ensure test dependencies are scoped as test

  **Must NOT do**:
  - Do not add any production dependencies beyond what's needed for testing
  - Do not modify existing production dependencies

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `quick`
    - Reason: Simple XML modification task, no complex logic
  - **Skills**: [`git-master`]
    - `git-master`: For proper git commit with descriptive message
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: Not needed for simple dependency addition

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 1 (with Tasks 2-7)
  - **Blocks**: All subsequent tasks that require testing
  - **Blocked By**: None (can start immediately)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - Current pom.xml structure at line 18-25 - dependency format and placement

  **External References** (libraries and frameworks):
  - JUnit 5 official docs: https://junit.org/junit5/docs/current/user-guide/#running-tests-build-maven
  - Mockito Maven setup: https://site.mockito.org/

  **WHY Each Reference Matters**:
  - Current pom.xml shows the existing dependency structure and formatting style to follow
  - Official docs ensure correct version and scope usage for JUnit 5 and Mockito

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [ ] pom.xml contains junit-jupiter-api and junit-jupiter-engine dependencies
  - [ ] pom.xml contains mockito-core dependency
  - [ ] All test dependencies have scope "test"
  - [ ] mvn dependency:tree shows correct dependencies

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):**

  ```
  Scenario: Verify JUnit 5 dependencies are correctly added
    Tool: Bash (mvn)
    Preconditions: Clean project state with current pom.xml
    Steps:
      1. Add JUnit 5 and Mockito dependencies to pom.xml as specified
      2. Run mvn dependency:tree -Dscope=test
      3. Verify output contains org.junit.jupiter:junit-jupiter-api and org.mockito:mockito-core
    Expected Result: mvn dependency:tree shows JUnit 5 and Mockito in test scope
    Failure Indicators: Missing dependencies, wrong scope, build failures
    Evidence: .sisyphus/evidence/task-1-junit-dependencies.txt

  Scenario: Verify project still compiles with new dependencies
    Tool: Bash (mvn)
    Preconditions: JUnit dependencies added to pom.xml
    Steps:
      1. Run mvn clean compile
      2. Check exit code is 0
    Expected Result: Build succeeds with exit code 0
    Evidence: .sisyphus/evidence/task-1-compile-success.txt
  ```

  **Evidence to Capture**:
  - [ ] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [ ] Terminal output for dependency tree and compile commands

  **Commit**: YES
  - Message: `build(deps): add JUnit 5 and Mockito test dependencies`
  - Files: `pom.xml`
  - Pre-commit: `mvn clean compile`

- [x] 2. Create core package structure and ActorId interface

  **What to do**:
  - Create ActorId.java interface in src/main/java/me/kuuds/kactor/core/
  - Define ActorId as an interface with methods for equality, hashcode, and string representation
  - Create corresponding test file ActorIdTest.java in src/test/java/me/kuuds/kactor/core/
  - Write failing tests for ActorId interface contract

  **Must NOT do**:
  - Do not implement concrete ActorId classes yet (that's Task 8)
  - Do not add any methods beyond basic identity contract

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `quick`
    - Reason: Simple interface definition with clear requirements
  - **Skills**: [`git-master`]
    - `git-master`: For proper file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: Not needed for straightforward interface definition

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 1 (with Tasks 1, 3-7)
  - **Blocks**: Task 8 (ActorId implementations)
  - **Blocked By**: None (can start immediately)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - AGENTS.md line 30 - ActorId should be an interface in core package

  **API/Type References** (contracts to implement against):
  - Requirements document section 4, line 50 - ActorId as interface with UUID/String implementations

  **Test References** (testing patterns to follow):
  - Standard Java interface testing patterns for equals/hashCode/toString

  **WHY Each Reference Matters**:
  - AGENTS.md confirms the expected location and nature of ActorId
  - Requirements document specifies the exact purpose and scope
  - Standard testing patterns ensure proper interface contract validation

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [ ] ActorId.java exists in src/main/java/me/kuuds/kactor/core/
  - [ ] ActorIdTest.java exists in src/test/java/me/kuuds/kactor/core/
  - [ ] Tests fail initially (RED phase) because interface has no implementation
  - [ ] Interface defines appropriate methods for identity comparison

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):**

  ```
  Scenario: Verify ActorId interface file exists and compiles
    Tool: Bash (mvn)
    Preconditions: Empty core directory
    Steps:
      1. Create ActorId.java with interface definition
      2. Run mvn compile
      3. Verify compilation succeeds
    Expected Result: ActorId.java compiles without errors
    Failure Indicators: Compilation errors, wrong package declaration
    Evidence: .sisyphus/evidence/task-2-actorid-compile.txt

  Scenario: Verify ActorId test file exists and follows TDD pattern
    Tool: Bash (mvn)
    Preconditions: ActorId interface created
    Steps:
      1. Create ActorIdTest.java with failing tests
      2. Run mvn test -Dtest=ActorIdTest
      3. Verify tests fail as expected (RED phase)
    Expected Result: Tests exist and fail appropriately for unimplemented interface
    Evidence: .sisyphus/evidence/task-2-actorid-test-red.txt
  ```

  **Evidence to Capture**:
  - [ ] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [ ] Terminal output showing compilation and test results

  **Commit**: YES
  - Message: `feat(core): add ActorId interface with TDD tests`
  - Files: `src/main/java/me/kuuds/kactor/core/ActorId.java`, `src/test/java/me/kuuds/kactor/core/ActorIdTest.java`
  - Pre-commit: `mvn compile`

- [x] 3. Create ActorRef interface

  **What to do**:
  - Create ActorRef.java interface in src/main/java/me/kuuds/kactor/core/
  - Define ActorRef with methods for sending messages to actors
  - Include tell method for fire-and-forget messaging
  - Create corresponding test file ActorRefTest.java in src/test/java/me/kuuds/kactor/core/
  - Write failing tests for ActorRef interface contract

  **Must NOT do**:
  - Do not implement concrete ActorRef classes yet
  - Do not add request-reply or pub/sub methods (violates anti-patterns)

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `quick`
    - Reason: Simple interface definition following clear requirements
  - **Skills**: [`git-master`]
    - `git-master`: For proper file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: Not needed for straightforward interface work

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 1 (with Tasks 1-2, 4-7)
  - **Blocks**: System implementation tasks that need ActorRef
  - **Blocked By**: None (can start immediately)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - AGENTS.md line 31 - ActorRef should be an interface in core package

  **API/Type References** (contracts to implement against):
  - Requirements document section 4, line 51 - ActorRef for message delivery without exposing Actor instances

  **Anti-Patterns to Avoid**:
  - AGENTS.md line 48 - No Pub/Sub or send/reply messaging patterns

  **WHY Each Reference Matters**:
  - AGENTS.md confirms location and interface nature
  - Requirements specify the exact purpose: message delivery without exposing Actor instances
  - Anti-patterns guide ensures we don't accidentally implement forbidden patterns

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [x] ActorRef.java exists in src/main/java/me/kuuds/kactor/core/
  - [x] ActorRefTest.java exists in src/test/java/me/kuuds/kactor/core/
  - [x] Tests fail initially (RED phase) because interface has no implementation
  - [x] Interface includes tell method for message sending

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):

  ```
  Scenario: Verify ActorRef interface file exists and compiles
    Tool: Bash (mvn)
    Preconditions: Core package structure exists
    Steps:
      1. Create ActorRef.java with interface definition including tell method
      2. Run mvn compile
      3. Verify compilation succeeds
    Expected Result: ActorRef.java compiles without errors
    Failure Indicators: Compilation errors, missing tell method, wrong package
    Evidence: .sisyphus/evidence/task-3-actorref-compile.txt

  Scenario: Verify ActorRef test file exists and follows TDD pattern
    Tool: Bash (mvn)
    Preconditions: ActorRef interface created
    Steps:
      1. Create ActorRefTest.java with failing tests for tell method
      2. Run mvn test -Dtest=ActorRefTest
      3. Verify tests fail as expected (RED phase)
    Expected Result: Tests exist and fail appropriately for unimplemented interface
    Evidence: .sisyphus/evidence/task-3-actorref-test-red.txt
  ```

  **Evidence to Capture**:
  - [x] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [x] Terminal output showing compilation and test results

  **Commit**: YES
  - Message: `feat(core): add ActorRef interface with TDD tests`
  - Files: `src/main/java/me/kuuds/kactor/core/ActorRef.java`, `src/test/java/me/kuuds/kactor/core/ActorRefTest.java`
  - Pre-commit: `mvn compile`

- [x] 4. Create Actor interface with lifecycle hooks

  **What to do**:
  - Create Actor.java interface in src/main/java/me/kuuds/kactor/core/
  - Define lifecycle methods: start, stop, onMessage, onTimer
  - Include context parameter for ActorContext access
  - Create corresponding test file ActorTest.java in src/test/java/me/kuuds/kactor/core/
  - Write failing tests for Actor interface contract

  **Must NOT do**:
  - Do not implement concrete Actor classes yet (that's Task 11)
  - Do not add DI container integration (violates anti-patterns)

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `quick`
    - Reason: Interface definition with clear lifecycle requirements
  - **Skills**: [`git-master`]
    - `git-master`: For proper file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: Not needed for straightforward interface definition

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 1 (with Tasks 1-3, 5-7)
  - **Blocks**: AbstractActor implementation and supervision strategies
  - **Blocked By**: None (can start immediately)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - AGENTS.md line 30 - Actor should be an interface in core package

  **API/Type References** (contracts to implement against):
  - Requirements document section 4, line 53 - Actor lifecycle hooks: start, stop, onMessage, onTimer

  **Anti-Patterns to Avoid**:
  - AGENTS.md line 47 - No DI container integration

  **WHY Each Reference Matters**:
  - AGENTS.md confirms the expected location and interface nature
  - Requirements document specifies exact lifecycle methods needed
  - Anti-patterns ensure we maintain clean separation from DI containers

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [x] Actor.java exists in src/main/java/me/kuuds/kactor/core/
  - [x] ActorTest.java exists in src/test/java/me/kuuds/kactor/core/
  - [x] Tests fail initially (RED phase) because interface has no implementation
  - [x] Interface includes all four lifecycle methods with proper signatures

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):

  ```
  Scenario: Verify Actor interface file exists and compiles
    Tool: Bash (mvn)
    Preconditions: Core package structure exists
    Steps:
      1. Create Actor.java with interface definition including all lifecycle methods
      2. Run mvn compile
      3. Verify compilation succeeds
    Expected Result: Actor.java compiles without errors
    Failure Indicators: Compilation errors, missing lifecycle methods, wrong signatures
    Evidence: .sisyphus/evidence/task-4-actor-compile.txt

  Scenario: Verify Actor test file exists and follows TDD pattern
    Tool: Bash (mvn)
    Preconditions: Actor interface created
    Steps:
      1. Create ActorTest.java with failing tests for all lifecycle methods
      2. Run mvn test -Dtest=ActorTest
      3. Verify tests fail as expected (RED phase)
    Expected Result: Tests exist and fail appropriately for unimplemented interface
    Evidence: .sisyphus/evidence/task-4-actor-test-red.txt
  ```

  **Evidence to Capture**:
  - [x] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [x] Terminal output showing compilation and test results

  **Commit**: YES
  - Message: `feat(core): add Actor interface with lifecycle hooks and TDD tests`
  - Files: `src/main/java/me/kuuds/kactor/core/Actor.java`, `src/test/java/me/kuuds/kactor/core/ActorTest.java`
  - Pre-commit: `mvn compile`

- [x] 5. Create ActorContext interface

  **What to do**:
  - Create ActorContext.java interface in src/main/java/me/kuuds/kactor/core/
  - Define methods for accessing ActorRef, Scheduler/Timers, Logger
  - Include methods for custom service access (without DI integration)
  - Create corresponding test file ActorContextTest.java in src/test/java/me/kuuds/kactor/core/
  - Write failing tests for ActorContext interface contract

  **Must NOT do**:
  - Do not integrate any DI container (violates anti-patterns)
  - Do not implement concrete context classes yet

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `quick`
    - Reason: Interface definition with clear service access requirements
  - **Skills**: [`git-master`]
    - `git-master`: For proper file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: Not needed for straightforward interface work

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 1 (with Tasks 1-4, 6-7)
  - **Blocks**: AbstractActor implementation and custom context usage
  - **Blocked By**: None (can start immediately)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - AGENTS.md mentions ActorContext as abstract/base class

  **API/Type References** (contracts to implement against):
  - Requirements document section 4, lines 72-75 - ActorContext capabilities

  **Anti-Patterns to Avoid**:
  - AGENTS.md line 47 - No DI container integration
  - Requirements line 44-45 - Framework provides only abstract/base class

  **WHY Each Reference Matters**:
  - Requirements specify exactly what capabilities ActorContext should provide
  - Anti-patterns ensure we don't accidentally integrate DI containers
  - AGENTS.md confirms this is a core framework component

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [ ] ActorContext.java exists in src/main/java/me/kuuds/kactor/core/
  - [ ] ActorContextTest.java exists in src/test/java/me/kuuds/kactor/core/
  - [ ] Tests fail initially (RED phase) because interface has no implementation
  - [ ] Interface includes methods for ActorRef, Scheduler, Logger, and custom services

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):**

  ```
  Scenario: Verify ActorContext interface file exists and compiles
    Tool: Bash (mvn)
    Preconditions: Core package structure exists
    Steps:
      1. Create ActorContext.java with interface definition including all required methods
      2. Run mvn compile
      3. Verify compilation succeeds
    Expected Result: ActorContext.java compiles without errors
    Failure Indicators: Compilation errors, missing required methods, DI integration
    Evidence: .sisyphus/evidence/task-5-actorcontext-compile.txt

  Scenario: Verify ActorContext test file exists and follows TDD pattern
    Tool: Bash (mvn)
    Preconditions: ActorContext interface created
    Steps:
      1. Create ActorContextTest.java with failing tests for all methods
      2. Run mvn test -Dtest=ActorContextTest
      3. Verify tests fail as expected (RED phase)
    Expected Result: Tests exist and fail appropriately for unimplemented interface
    Evidence: .sisyphus/evidence/task-5-actorcontext-test-red.txt
  ```

  **Evidence to Capture**:
  - [ ] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [ ] Terminal output showing compilation and test results

  **Commit**: YES
  - Message: `feat(core): add ActorContext interface with TDD tests`
  - Files: `src/main/java/me/kuuds/kactor/core/ActorContext.java`, `src/test/java/me/kuuds/kactor/core/ActorContextTest.java`
  - Pre-commit: `mvn compile`

- [x] 6. Create ActorSystem interface

  **What to do**:
  - Create ActorSystem.java interface in src/main/java/me/kuuds/kactor/core/
  - Define methods for actor creation, system lifecycle management
  - Include methods for accessing system-level services
  - Create corresponding test file ActorSystemTest.java in src/test/java/me/kuuds/kactor/core/
  - Write failing tests for ActorSystem interface contract

  **Must NOT do**:
  - Do not implement concrete ActorSystem classes yet (that's Task 15)
  - Do not add system-level dependencies beyond core interfaces

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `quick`
    - Reason: Interface definition for main entry point with clear requirements
  - **Skills**: [`git-master`]
    - `git-master`: For proper file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: Not needed for straightforward interface definition

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 1 (with Tasks 1-5, 7)
  - **Blocks**: DefaultActorSystem implementation and system integration
  - **Blocked By**: None (can start immediately)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - AGENTS.md line 33 - ActorSystem should be an interface in core package

  **API/Type References** (contracts to implement against):
  - Requirements document implies ActorSystem as main entry point
  - AGENTS.md line 33 - Main entry point for actor system

  **WHY Each Reference Matters**:
  - AGENTS.md confirms location and interface nature as main entry point
  - This is the primary user-facing API for the framework

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [x] ActorSystem.java exists in src/main/java/me/kuuds/kactor/core/
  - [x] ActorSystemTest.java exists in src/test/java/me/kuuds/kactor/core/
  - [x] Tests fail initially (RED phase) because interface has no implementation
  - [x] Interface includes methods for actor creation and system management

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):

  ```
  Scenario: Verify ActorSystem interface file exists and compiles
    Tool: Bash (mvn)
    Preconditions: Core package structure exists
    Steps:
      1. Create ActorSystem.java with interface definition including actor creation methods
      2. Run mvn compile
      3. Verify compilation succeeds
    Expected Result: ActorSystem.java compiles without errors
    Failure Indicators: Compilation errors, missing core methods, wrong package
    Evidence: .sisyphus/evidence/task-6-actorsystem-compile.txt

  Scenario: Verify ActorSystem test file exists and follows TDD pattern
    Tool: Bash (mvn)
    Preconditions: ActorSystem interface created
    Steps:
      1. Create ActorSystemTest.java with failing tests for core methods
      2. Run mvn test -Dtest=ActorSystemTest
      3. Verify tests fail as expected (RED phase)
    Expected Result: Tests exist and fail appropriately for unimplemented interface
    Evidence: .sisyphus/evidence/task-6-actorsystem-test-red.txt
  ```

  **Evidence to Capture**:
  - [x] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [x] Terminal output showing compilation and test results

  **Commit**: YES
  - Message: `feat(core): add ActorSystem interface with TDD tests`
  - Files: `src/main/java/me/kuuds/kactor/core/ActorSystem.java`, `src/test/java/me/kuuds/kactor/core/ActorSystemTest.java`
  - Pre-commit: `mvn compile`

- [x] 7. Create ActorMessage and DeliveryOptions interfaces

  **What to do**:
  - Create ActorMessage.java interface in src/main/java/me/kuuds/kactor/core/
  - Define generic ActorMessage<T> with body, headers, recipient, deliveryOptions
  - Create DeliveryOptions.java interface with timeout and priority fields
  - Headers should use Map<String, String> with JSON serialization
  - Create corresponding test files ActorMessageTest.java and DeliveryOptionsTest.java
  - Write failing tests for both interfaces

  **Must NOT do**:
  - Do not implement codec extensions (violates anti-patterns)
  - Do not add reply/sender fields (violates anti-patterns)
  - Do not implement concrete message classes yet

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `quick`
    - Reason: Interface definitions with clear message model requirements
  - **Skills**: [`git-master`]
    - `git-master`: For proper file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: Not needed for straightforward interface work

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 1 (with Tasks 1-6)
  - **Blocks**: MessageProcessor implementation and message handling
  - **Blocked By**: None (can start immediately)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - AGENTS.md mentions Message API in core package

  **API/Type References** (contracts to implement against):
  - Requirements document section 4, lines 63-67 - ActorMessage structure
  - Requirements document section 4, line 67 - DeliveryOptions with timeout/priority
  - Requirements document section 3, line 39-40 - Headers as Map<String, String> with JSON serialization

  **Anti-Patterns to Avoid**:
  - AGENTS.md line 49 - No codec extensions
  - Requirements line 39 - No reply/replyTo/sender fields

  **WHY Each Reference Matters**:
  - Requirements specify exact message structure and constraints
  - Anti-patterns ensure we don't implement forbidden features like codecs or reply patterns
  - JSON serialization requirement guides header implementation approach

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [ ] ActorMessage.java exists in src/main/java/me/kuuds/kactor/core/
  - [ ] DeliveryOptions.java exists in src/main/java/me/kuuds/kactor/core/
  - [ ] Both test files exist in src/test/java/me/kuuds/kactor/core/
  - [ ] Tests fail initially (RED phase) because interfaces have no implementation
  - [ ] ActorMessage<T> includes body, headers, recipient, deliveryOptions
  - [ ] DeliveryOptions includes timeout and priority fields
  - [ ] Headers use Map<String, String> type

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):**

  ```
  Scenario: Verify message interfaces exist and compile
    Tool: Bash (mvn)
    Preconditions: Core package structure exists
    Steps:
      1. Create ActorMessage.java and DeliveryOptions.java with specified structure
      2. Run mvn compile
      3. Verify compilation succeeds
    Expected Result: Both interfaces compile without errors
    Failure Indicators: Compilation errors, wrong generic types, missing fields
    Evidence: .sisyphus/evidence/task-7-message-compile.txt

  Scenario: Verify message test files exist and follow TDD pattern
    Tool: Bash (mvn)
    Preconditions: Message interfaces created
    Steps:
      1. Create ActorMessageTest.java and DeliveryOptionsTest.java with failing tests
      2. Run mvn test -Dtest=ActorMessageTest,DeliveryOptionsTest
      3. Verify tests fail as expected (RED phase)
    Expected Result: Tests exist and fail appropriately for unimplemented interfaces
    Evidence: .sisyphus/evidence/task-7-message-test-red.txt
  ```

  **Evidence to Capture**:
  - [ ] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [ ] Terminal output showing compilation and test results

  **Commit**: YES
  - Message: `feat(core): add ActorMessage and DeliveryOptions interfaces with TDD tests`
  - Files: `src/main/java/me/kuuds/kactor/core/ActorMessage.java`, `src/main/java/me/kuuds/kactor/core/DeliveryOptions.java`, `src/test/java/me/kuuds/kactor/core/ActorMessageTest.java`, `src/test/java/me/kuuds/kactor/core/DeliveryOptionsTest.java`
  - Pre-commit: `mvn compile`

- [x] 8. Implement ActorId default implementations (UUID/String)

  **What to do**:
  - Create StringActorId.java class in src/main/java/me/kuuds/kactor/core/
  - Create UUIDActorId.java class in src/main/java/me/kuuds/kactor/core/
  - Implement proper equals, hashCode, and toString methods
  - Update ActorIdTest.java to test both implementations
  - Ensure tests pass (GREEN phase)

  **Must NOT do**:
  - Do not add additional ActorId implementations beyond UUID and String
  - Do not modify the ActorId interface

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `unspecified-high`
    - Reason: Implementation of concrete classes with proper identity semantics
  - **Skills**: [`git-master`]
    - `git-master`: For proper file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: Not needed for straightforward identity implementation

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 2 (with Tasks 9-14)
  - **Blocks**: System implementation that uses ActorId
  - **Blocked By**: Task 2 (ActorId interface)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - Requirements document section 4, line 50 - ActorId with UUID and String implementations
  - AGENTS.md line 50 - DefaultActorSystem implementation location

  **API/Type References** (contracts to implement against):
  - ActorId interface from Task 2
  - Java standard UUID and String classes

  **WHY Each Reference Matters**:
  - Requirements specify exactly which implementations are needed
  - ActorId interface defines the contract to implement
  - Standard Java classes provide the underlying identity mechanisms

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [x] StringActorId.java and UUIDActorId.java exist in core package
  - [x] Both classes implement ActorId interface correctly
  - [x] Tests pass for both implementations (GREEN phase)
  - [x] Proper equals/hashCode/toString behavior verified

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):**

  ```
  Scenario: Verify ActorId implementations compile and pass tests
    Tool: Bash (mvn)
    Preconditions: ActorId interface exists
    Steps:
      1. Create StringActorId and UUIDActorId implementations
      2. Run mvn compile
      3. Run mvn test -Dtest=ActorIdTest
      4. Verify all tests pass
    Expected Result: Compilation succeeds and all ActorId tests pass
    Failure Indicators: Compilation errors, test failures, incorrect identity behavior
    Evidence: .sisyphus/evidence/task-8-actorid-green.txt

  Scenario: Verify ActorId implementations have proper identity semantics
    Tool: Bash (mvn)
    Preconditions: ActorId implementations created
    Steps:
      1. Create test that verifies equals/hashCode consistency
      2. Run specific identity test
      3. Verify results are correct
    Expected Result: Identity semantics work correctly for both implementations
    Evidence: .sisyphus/evidence/task-8-actorid-identity.txt
  ```

  **Evidence to Capture**:
  - [x] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [x] Terminal output showing compilation and test results

  **Commit**: YES
  - Message: `feat(core): implement ActorId UUID and String implementations`
  - Files: `src/main/java/me/kuuds/kactor/core/StringActorId.java`, `src/main/java/me/kuuds/kactor/core/UUIDActorId.java`, `src/test/java/me/kuuds/kactor/core/ActorIdTest.java`
  - Pre-commit: `mvn test -Dtest=ActorIdTest`

- [x] 9. Implement ActorMessage with JSON header serialization

  **What to do**:
  - Create concrete ActorMessage implementation class
  - Implement headers as Map<String, String> with JSON serialization
  - Ensure proper generic type handling for body
  - Update ActorMessageTest.java to test JSON serialization
  - Ensure tests pass (GREEN phase)

  **Must NOT do**:
  - Do not implement codec extensions (violates anti-patterns)
  - Do not add reply/sender fields (violates anti-patterns)

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `unspecified-high`
    - Reason: Message implementation with JSON serialization requirements
  - **Skills**: [`git-master`]
    - `git-master`: For proper file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: Not needed for straightforward message implementation

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 2 (with Tasks 8, 10-14)
  - **Blocks**: MessageProcessor and system message handling
  - **Blocked By**: Task 7 (ActorMessage interface)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - Requirements document section 3, line 39-40 - Headers as Map<String, String> with JSON serialization
  - Requirements document section 4, lines 63-67 - ActorMessage structure

  **API/Type References** (contracts to implement against):
  - ActorMessage interface from Task 7
  - Java standard Map and JSON libraries

  **Anti-Patterns to Avoid**:
  - AGENTS.md line 49 - No codec extensions
  - Requirements line 39 - No reply/replyTo/sender fields

  **WHY Each Reference Matters**:
  - Requirements specify exact serialization approach for headers
  - ActorMessage interface defines the contract to implement
  - Anti-patterns ensure we don't implement forbidden features

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [x] ActorMessage implementation class exists in appropriate package
  - [x] Headers properly serialize/deserialize as JSON
  - [x] Generic body type handled correctly
  - [x] Tests pass for message functionality (GREEN phase)

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):

  ```
  Scenario: Verify ActorMessage implementation compiles and passes tests
    Tool: Bash (mvn)
    Preconditions: ActorMessage interface exists
    Steps:
      1. Create ActorMessage implementation with JSON header serialization
      2. Run mvn compile
      3. Run mvn test -Dtest=ActorMessageTest
      4. Verify all tests pass
    Expected Result: Compilation succeeds and all ActorMessage tests pass
    Failure Indicators: Compilation errors, JSON serialization failures, test failures
    Evidence: .sisyphus/evidence/task-9-actormsg-green.txt

  Scenario: Verify JSON header serialization works correctly
    Tool: Bash (mvn)
    Preconditions: ActorMessage implementation created
    Steps:
      1. Create test with complex headers containing special characters
      2. Serialize and deserialize headers
      3. Verify data integrity
    Expected Result: Headers serialize/deserialize correctly with JSON
    Evidence: .sisyphus/evidence/task-9-actormsg-json.txt
  ```

  **Evidence to Capture**:
  - [x] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [x] Terminal output showing compilation and test results

  **Commit**: YES
  - Message: `feat(core): implement ActorMessage with JSON header serialization`
  - Files: `src/main/java/me/kuuds/kactor/core/ActorMessage.java`, `src/test/java/me/kuuds/kactor/core/ActorMessageTest.java`
  - Pre-commit: `mvn test -Dtest=ActorMessageTest`

- [x] 10. Implement DeliveryOptions with timeout and priority

  **What to do**:
  - Create DeliveryOptions implementation class
  - Include timeout (long) and priority (int) fields
  - Provide builder or constructor for easy creation
  - Update DeliveryOptionsTest.java to test timeout and priority functionality
  - Ensure tests pass (GREEN phase)

  **Must NOT do**:
  - Do not add additional fields beyond timeout and priority
  - Do not implement complex delivery logic (that's for system layer)

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `unspecified-high`
    - Reason: Simple data class implementation with specific fields
  - **Skills**: [`git-master`]
    - `git-master`: For proper file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: Not needed for straightforward data class

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 2 (with Tasks 8-9, 11-14)
  - **Blocks**: System implementation that uses DeliveryOptions
  - **Blocked By**: Task 7 (DeliveryOptions interface)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - Requirements document section 4, line 67 - DeliveryOptions with timeout/priority
  - User decision: "Timeout + Priority" fields for MVP

  **API/Type References** (contracts to implement against):
  - DeliveryOptions interface from Task 7
  - Java standard types for timeout (long) and priority (int)

  **WHY Each Reference Matters**:
  - Requirements and user decisions specify exact fields needed
  - DeliveryOptions interface defines the contract to implement
  - Standard Java types provide appropriate data representation

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [x] DeliveryOptions implementation class exists
  - [x] Contains timeout and priority fields as specified
  - [x] Provides appropriate constructors/builders
  - [x] Tests pass for DeliveryOptions functionality (GREEN phase)

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):

  ```
  Scenario: Verify DeliveryOptions implementation compiles and passes tests
    Tool: Bash (mvn)
    Preconditions: DeliveryOptions interface exists
    Steps:
      1. Create DeliveryOptions implementation with timeout and priority
      2. Run mvn compile
      3. Run mvn test -Dtest=DeliveryOptionsTest
      4. Verify all tests pass
    Expected Result: Compilation succeeds and all DeliveryOptions tests pass
    Failure Indicators: Compilation errors, missing fields, test failures
    Evidence: .sisyphus/evidence/task-10-deliveryopts-green.txt

  Scenario: Verify DeliveryOptions handles edge cases correctly
    Tool: Bash (mvn)
    Preconditions: DeliveryOptions implementation created
    Steps:
      1. Create test with negative timeout and priority values
      2. Verify appropriate handling/validation
      3. Test default values
    Expected Result: DeliveryOptions handles edge cases appropriately
    Evidence: .sisyphus/evidence/task-10-deliveryopts-edge.txt
  ```

  **Evidence to Capture**:
  - [x] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [x] Terminal output showing compilation and test results

  **Commit**: YES
  - Message: `feat(core): implement DeliveryOptions with timeout and priority`
  - Files: `src/main/java/me/kuuds/kactor/core/DeliveryOptions.java`, `src/test/java/me/kuuds/kactor/core/DeliveryOptionsTest.java`
  - Pre-commit: `mvn test -Dtest=DeliveryOptionsTest`

- [x] 11. Create AbstractActor base class

  **What to do**:
  - Create AbstractActor.java class in src/main/java/me/kuuds/kactor/core/
  - Implement basic Actor interface with lifecycle management
  - Include ActorContext storage and access
  - Provide template methods for lifecycle hooks
  - Create corresponding test file AbstractActorTest.java
  - Write tests and ensure they pass (GREEN phase)

  **Must NOT do**:
  - Do not integrate DI container (violates anti-patterns)
  - Do not implement complex business logic (keep it abstract/base)

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `unspecified-high`
    - Reason: Base class implementation with lifecycle management
  - **Skills**: [`git-master`]
    - `git-master`: For proper file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: Not needed for straightforward base class

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 2 (with Tasks 8-10, 12-14)
  - **Blocks**: Concrete actor implementations and system integration
  - **Blocked By**: Tasks 4-5 (Actor and ActorContext interfaces)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - AGENTS.md line 34 - AbstractActor as base implementation for actors
  - Requirements document section 4, line 53 - Actor lifecycle hooks

  **API/Type References** (contracts to implement against):
  - Actor interface from Task 4
  - ActorContext interface from Task 5

  **Anti-Patterns to Avoid**:
  - AGENTS.md line 47 - No DI container integration

  **WHY Each Reference Matters**:
  - AGENTS.md confirms AbstractActor as the base implementation pattern
  - Requirements specify exact lifecycle hooks needed
  - Anti-patterns ensure we maintain clean separation from DI containers

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [ ] AbstractActor.java exists in core package
  - [ ] Implements Actor interface correctly
  - [ ] Provides proper lifecycle management
  - [ ] Tests pass for AbstractActor functionality (GREEN phase)

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):**

  ```
  Scenario: Verify AbstractActor compiles and passes tests
    Tool: Bash (mvn)
    Preconditions: Actor and ActorContext interfaces exist
    Steps:
      1. Create AbstractActor implementation
      2. Run mvn compile
      3. Run mvn test -Dtest=AbstractActorTest
      4. Verify all tests pass
    Expected Result: Compilation succeeds and all AbstractActor tests pass
    Failure Indicators: Compilation errors, lifecycle management issues, test failures
    Evidence: .sisyphus/evidence/task-11-abstractactor-green.txt

  Scenario: Verify AbstractActor lifecycle hooks work correctly
    Tool: Bash (mvn)
    Preconditions: AbstractActor implementation created
    Steps:
      1. Create test that exercises start, stop, onMessage, onTimer hooks
      2. Verify proper execution order and context access
      3. Test error handling in lifecycle methods
    Expected Result: Lifecycle hooks execute correctly with proper context
    Evidence: .sisyphus/evidence/task-11-abstractactor-lifecycle.txt
  ```

  **Evidence to Capture**:
  - [ ] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [ ] Terminal output showing compilation and test results

  **Commit**: YES
  - Message: `feat(core): create AbstractActor base class with lifecycle management`
  - Files: `src/main/java/me/kuuds/kactor/core/AbstractActor.java`, `src/test/java/me/kuuds/kactor/core/AbstractActorTest.java`
  - Pre-commit: `mvn test -Dtest=AbstractActorTest`

- [x] 12. Implement basic mailbox strategies

  **What to do**:
  - Create ActorMailbox.java interface and implementations in core package
  - Implement bounded and unbounded mailbox strategies
  - Implement discard-oldest overflow policy as specified
  - Create corresponding test files for mailbox strategies
  - Write tests and ensure they pass (GREEN phase)

  **Must NOT do**:
  - Do not implement complex mailbox policies beyond discard-oldest
  - Do not couple mailbox implementation to specific actor types

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `unspecified-high`
    - Reason: Queue/concurrency implementation with specific overflow policies
  - **Skills**: [`git-master`]
    - `git-master`: For proper file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: Not needed for standard queue implementation

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 2 (with Tasks 8-11, 13-14)
  - **Blocks**: MessageProcessor and dispatcher implementation
  - **Blocked By**: Task 7 (ActorMessage interface)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - Requirements document section 4, line 54 - Mailbox strategies with discard/block policies
  - User decision: "Discard oldest" for mailbox overflow handling
  - AGENTS.md line 53 - Mailbox strategies support bounded/unbounded queues

  **API/Type References** (contracts to implement against):
  - ActorMessage interface from Task 7
  - Java standard concurrent queue implementations

  **WHY Each Reference Matters**:
  - Requirements and user decisions specify exact mailbox behavior needed
  - ActorMessage interface defines the message type to queue
  - Standard Java concurrent utilities provide appropriate underlying implementation

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [ ] ActorMailbox interface and implementations exist
  - [ ] Bounded and unbounded strategies implemented
  - [ ] Discard-oldest policy works correctly
  - [ ] Tests pass for mailbox functionality (GREEN phase)

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):**

  ```
  Scenario: Verify mailbox implementations compile and pass tests
    Tool: Bash (mvn)
    Preconditions: ActorMessage interface exists
    Steps:
      1. Create ActorMailbox interface and implementations
      2. Run mvn compile
      3. Run mvn test -Dtest=ActorMailboxTest
      4. Verify all tests pass
    Expected Result: Compilation succeeds and all mailbox tests pass
    Failure Indicators: Compilation errors, incorrect overflow behavior, test failures
    Evidence: .sisyphus/evidence/task-12-mailbox-green.txt

  Scenario: Verify discard-oldest policy works under load
    Tool: Bash (mvn)
    Preconditions: Mailbox implementations created
    Steps:
      1. Create bounded mailbox with small capacity
      2. Fill mailbox beyond capacity
      3. Verify oldest messages are discarded
    Expected Result: Discard-oldest policy functions correctly under overflow
    Evidence: .sisyphus/evidence/task-12-mailbox-overflow.txt
  ```

  **Evidence to Capture**:
  - [ ] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [ ] Terminal output showing compilation and test results

  **Commit**: YES
  - Message: `feat(core): implement mailbox strategies with discard-oldest policy`
  - Files: `src/main/java/me/kuuds/kactor/core/ActorMailbox.java`, `src/main/java/me/kuuds/kactor/core/BoundedMailbox.java`, `src/main/java/me/kuuds/kactor/core/UnboundedMailbox.java`, `src/test/java/me/kuuds/kactor/core/ActorMailboxTest.java`
  - Pre-commit: `mvn test -Dtest=ActorMailboxTest`

- [x] 13. Create ActorException hierarchy

  **What to do**:
  - Create ActorException.java base exception class in core package
  - Create specific exception subclasses (ActorNotRegisteredException, etc.)
  - Follow Java exception hierarchy best practices
  - Create corresponding test files for exceptions
  - Write tests and ensure they pass (GREEN phase)

  **Must NOT do**:
  - Do not create overly complex exception hierarchy
  - Do not duplicate existing Java exception types unnecessarily

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `quick`
    - Reason: Simple exception class creation following standard patterns
  - **Skills**: [`git-master`]
    - `git-master`: For proper file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: Not needed for straightforward exception classes

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 2 (with Tasks 8-12, 14)
  - **Blocks**: Error handling and supervision strategies
  - **Blocked By**: None (can start immediately, but logically follows core interfaces)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - AGENTS.md line 50 - DefaultActorSystem implementation location

  **API/Type References** (contracts to implement against):
  - Java Exception class as base
  - Java RuntimeException for unchecked exceptions

  **WHY Each Reference Matters**:
  - Exception hierarchy is fundamental to error handling
  - Java standard exception patterns ensure consistent behavior

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [x] ActorException.java exists in core package
  - [x] ActorNotRegisteredException.java exists
  - [x] Exception hierarchy follows Java best practices
  - [x] Tests pass for exception handling (GREEN phase)

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):

  ```
  Scenario: Verify exception classes compile and pass tests
    Tool: Bash (mvn)
    Preconditions: Core package exists
    Steps:
      1. Create ActorException and subclasses
      2. Run mvn compile
      3. Run mvn test for exception tests
      4. Verify all tests pass
    Expected Result: Compilation succeeds and exception tests pass
    Failure Indicators: Compilation errors, incorrect exception hierarchy
    Evidence: .sisyphus/evidence/task-13-exception-green.txt
  ```

  **Evidence to Capture**:
  - [x] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [x] Terminal output showing compilation and test results

  **Commit**: YES
  - Message: `feat(core): add ActorException hierarchy`
  - Files: `src/main/java/me/kuuds/kactor/core/ActorException.java`, `src/main/java/me/kuuds/kactor/core/ActorNotRegisteredException.java`
  - Pre-commit: `mvn compile`

- [x] 15. Implement DefaultActorSystem with thread pool management

  **What to do**:
  - Create DefaultActorSystem.java class in src/main/java/me/kuuds/kactor/system/
  - Implement ActorSystem interface with actor creation and lifecycle management
  - Implement thread pool allocation per actor type (same type shares pool)
  - Integrate with mailbox strategies and message processing
  - Create corresponding test file DefaultActorSystemTest.java
  - Write tests and ensure they pass (GREEN phase)

  **Must NOT do**:
  - Do not integrate DI container (violates anti-patterns)
  - Do not implement complex actor discovery beyond basic registration

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `deep`
    - Reason: Complex system-level implementation with concurrency and resource management
  - **Skills**: [`git-master`]
    - `git-master`: For proper file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: The deep category is more appropriate for system-level complexity

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 3 (with Tasks 16-20)
  - **Blocks**: All system integration and end-to-end testing
  - **Blocked By**: Tasks 1-14 (all core interfaces and implementations)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - AGENTS.md line 35 - DefaultActorSystem as default implementation
  - Requirements document section 4, line 55 - Thread pool allocation per actor type
  - AGENTS.md line 54 - Thread pool allocation per actor type (same type shares pool)

  **API/Type References** (contracts to implement against):
  - ActorSystem interface from Task 6
  - ActorMailbox implementations from Task 12
  - ActorId implementations from Task 8
  - Java standard ExecutorService and thread pool utilities

  **Anti-Patterns to Avoid**:
  - AGENTS.md line 47 - No DI container integration

  **WHY Each Reference Matters**:
  - AGENTS.md confirms DefaultActorSystem as the main system implementation
  - Requirements specify exact thread pool allocation strategy
  - Core interfaces define the contracts to implement
  - Standard Java concurrency utilities provide appropriate underlying implementation

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [ ] DefaultActorSystem.java exists in system package
  - [ ] Implements ActorSystem interface correctly
  - [ ] Thread pool allocation per actor type works correctly
  - [ ] Tests pass for system functionality (GREEN phase)

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):**

  ```
  Scenario: Verify DefaultActorSystem compiles and passes tests
    Tool: Bash (mvn)
    Preconditions: All core interfaces and implementations exist
    Steps:
      1. Create DefaultActorSystem implementation
      2. Run mvn compile
      3. Run mvn test -Dtest=DefaultActorSystemTest
      4. Verify all tests pass
    Expected Result: Compilation succeeds and all system tests pass
    Failure Indicators: Compilation errors, thread pool issues, test failures
    Evidence: .sisyphus/evidence/task-15-system-green.txt

  Scenario: Verify thread pool allocation per actor type works correctly
    Tool: Bash (mvn)
    Preconditions: DefaultActorSystem implementation created
    Steps:
      1. Create multiple actor types
      2. Verify same type actors share thread pool
      3. Verify different types use separate thread pools
    Expected Result: Thread pool allocation follows per-type sharing strategy
    Evidence: .sisyphus/evidence/task-15-system-threadpool.txt
  ```

  **Evidence to Capture**:
  - [ ] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [ ] Terminal output showing compilation and test results

  **Commit**: YES
  - Message: `feat(system): implement DefaultActorSystem with thread pool management`
  - Files: `src/main/java/me/kuuds/kactor/system/DefaultActorSystem.java`, `src/test/java/me/kuuds/kactor/system/DefaultActorSystemTest.java`
  - Pre-commit: `mvn test -Dtest=DefaultActorSystemTest`

- [x] 16. Implement MessageProcessor for message dispatching

  **What to do**:
  - Create MessageProcessor.java class in src/main/java/me/kuuds/kactor/system/
  - Implement message dispatching from mailboxes to actors
  - Ensure message ordering guarantees (same actor messages processed in order)
  - Integrate with thread pool management from DefaultActorSystem
  - Create corresponding test file MessageProcessorTest.java
  - Write tests and ensure they pass (GREEN phase)

  **Must NOT do**:
  - Do not implement Pub/Sub or request-reply patterns (violates anti-patterns)
  - Do not break message ordering guarantees for same actor

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `deep`
    - Reason: Complex message dispatching logic with ordering and concurrency requirements
  - **Skills**: [`git-master`]
    - `git-master`: For proper file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: The deep category is more appropriate for system-level complexity

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 3 (with Tasks 15, 17-20)
  - **Blocks**: End-to-end message flow testing
  - **Blocked By**: Tasks 15 (DefaultActorSystem), 12 (mailbox strategies)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - AGENTS.md mentions MessageProcessor in system package
  - Requirements document section 4, line 58 - Local dispatcher guaranteeing order
  - AGENTS.md line 52 - Actor lifecycle includes onMessage hook

  **API/Type References** (contracts to implement against):
  - ActorMailbox implementations from Task 12
  - Actor interface from Task 4
  - DefaultActorSystem from Task 15
  - Java standard concurrent utilities for message processing

  **Anti-Patterns to Avoid**:
  - AGENTS.md line 48 - No Pub/Sub or send/reply messaging patterns

  **WHY Each Reference Matters**:
  - AGENTS.md identifies MessageProcessor as a key system component
  - Requirements specify exact ordering guarantees needed
  - Core interfaces define the contracts for message processing
  - Anti-patterns ensure we don't implement forbidden messaging patterns

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [ ] MessageProcessor.java exists in system package
  - [ ] Message dispatching works correctly with ordering guarantees
  - [ ] Integrates properly with thread pool management
  - [ ] Tests pass for message processing functionality (GREEN phase)

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):**

  ```
  Scenario: Verify MessageProcessor compiles and passes tests
    Tool: Bash (mvn)
    Preconditions: DefaultActorSystem and mailbox implementations exist
    Steps:
      1. Create MessageProcessor implementation
      2. Run mvn compile
      3. Run mvn test -Dtest=MessageProcessorTest
      4. Verify all tests pass
    Expected Result: Compilation succeeds and all message processor tests pass
    Failure Indicators: Compilation errors, ordering violations, test failures
    Evidence: .sisyphus/evidence/task-16-processor-green.txt

  Scenario: Verify message ordering guarantees for same actor
    Tool: Bash (mvn)
    Preconditions: MessageProcessor implementation created
    Steps:
      1. Send multiple messages to same actor in specific order
      2. Verify messages are processed in same order
      3. Test with concurrent message sends
    Expected Result: Message ordering is preserved for same actor
    Evidence: .sisyphus/evidence/task-16-processor-ordering.txt
  ```

  **Evidence to Capture**:
  - [ ] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [ ] Terminal output showing compilation and test results

  **Commit**: YES
  - Message: `feat(system): implement MessageProcessor with ordering guarantees`
  - Files: `src/main/java/me/kuuds/kactor/system/MessageProcessor.java`, `src/test/java/me/kuuds/kactor/system/MessageProcessorTest.java`
  - Pre-commit: `mvn test -Dtest=MessageProcessorTest`

- [x] 17. Implement ActorService for actor lifecycle management

  **What to do**:
  - Create ActorService.java interface and implementation in system package
  - Implement actor creation, registration, and lifecycle management
  - Handle actor startup, shutdown, and error scenarios
  - Integrate with DefaultActorSystem and supervision strategies
  - Create corresponding test file ActorServiceTest.java
  - Write tests and ensure they pass (GREEN phase)

  **Must NOT do**:
  - Do not integrate DI container (violates anti-patterns)
  - Do not implement complex actor discovery beyond basic registration

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `deep`
    - Reason: Complex service implementation with lifecycle and error handling
  - **Skills**: [`git-master`]
    - `git-master`: For proper file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: The deep category is more appropriate for system-level complexity

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 3 (with Tasks 15-16, 18-20)
  - **Blocks**: End-to-end actor lifecycle testing
  - **Blocked By**: Tasks 15 (DefaultActorSystem), 13-14 (exceptions and strategies)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - AGENTS.md mentions ActorService in system package
  - Requirements document section 4, lines 18-19 - Actor lifecycle management
  - AGENTS.md line 52 - Actor lifecycle includes start, stop, onMessage, onTimer hooks

  **API/Type References** (contracts to implement against):
  - Actor interface from Task 4
  - ActorException hierarchy from Task 13
  - DefaultActorSystem from Task 15
  - Failure strategy interfaces from Task 14

  **Anti-Patterns to Avoid**:
  - AGENTS.md line 47 - No DI container integration

  **WHY Each Reference Matters**:
  - AGENTS.md identifies ActorService as a key system component
  - Requirements specify exact lifecycle management needs
  - Core interfaces define the contracts for actor management
  - Anti-patterns ensure we maintain clean separation from DI containers

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [ ] ActorService.java exists in system package
  - [ ] Actor lifecycle management works correctly
  - [ ] Integrates properly with supervision strategies
  - [ ] Tests pass for actor service functionality (GREEN phase)

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):**

  ```
  Scenario: Verify ActorService compiles and passes tests
    Tool: Bash (mvn)
    Preconditions: DefaultActorSystem and core interfaces exist
    Steps:
      1. Create ActorService implementation
      2. Run mvn compile
      3. Run mvn test -Dtest=ActorServiceTest
      4. Verify all tests pass
    Expected Result: Compilation succeeds and all actor service tests pass
    Failure Indicators: Compilation errors, lifecycle management issues, test failures
    Evidence: .sisyphus/evidence/task-17-service-green.txt

  Scenario: Verify actor lifecycle events are properly handled
    Tool: Bash (mvn)
    Preconditions: ActorService implementation created
    Steps:
      1. Create actor with lifecycle hooks
      2. Start, stop, and send messages to actor
      3. Verify lifecycle hooks are called in correct order
    Expected Result: Actor lifecycle events are handled correctly
    Evidence: .sisyphus/evidence/task-17-service-lifecycle.txt
  ```

  **Evidence to Capture**:
  - [ ] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [ ] Terminal output showing compilation and test results

  **Commit**: YES
  - Message: `feat(system): implement ActorService for lifecycle management`
  - Files: `src/main/java/me/kuuds/kactor/system/ActorService.java`, `src/main/java/me/kuuds/kactor/system/DefaultActorService.java`, `src/test/java/me/kuuds/kactor/system/ActorServiceTest.java`
  - Pre-commit: `mvn test -Dtest=ActorServiceTest`

- [x] 18. Implement supervision strategies (restart/stop)

  **What to do**:
  - Create concrete implementations of InitFailureStrategy and ProcessFailureStrategy
  - Implement basic restart and stop strategies as specified
  - Integrate with ActorService and exception handling
  - Create corresponding test files for supervision strategies
  - Write tests and ensure they pass (GREEN phase)

  **Must NOT do**:
  - Do not implement complex supervision strategies beyond basic restart/stop
  - Do not couple supervision logic to specific actor implementations

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `deep`
    - Reason: Error handling and supervision logic with system integration
  - **Skills**: [`git-master`]
    - `git-master`: For proper file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: The deep category is more appropriate for system-level complexity

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 3 (with Tasks 15-17, 19-20)
  - **Blocks**: Error handling and supervision testing
  - **Blocked By**: Tasks 13-14 (exceptions and strategy interfaces), 17 (ActorService)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - User decision: "Yes, basic" for supervision strategies in MVP
  - Requirements document section 4, line 78 - Supervision strategy reference
  - AGENTS.md line 55 - Supervision strategy references ThingsBoard approach

  **API/Type References** (contracts to implement against):
  - Failure strategy interfaces from Task 14
  - ActorException hierarchy from Task 13
  - ActorService from Task 17
  - Java standard functional interfaces for strategy patterns

  **WHY Each Reference Matters**:
  - User decisions specify basic restart/stop strategies for MVP
  - Requirements identify supervision as a core feature
  - Strategy interfaces define the contracts to implement
  - ActorService provides the integration point for supervision

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [ ] RestartStrategy.java and StopStrategy.java exist in system package
  - [ ] Implement failure strategy interfaces correctly
  - [ ] Basic restart and stop functionality works
  - [ ] Tests pass for supervision strategies (GREEN phase)

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):**

  ```
  Scenario: Verify supervision strategies compile and pass tests
    Tool: Bash (mvn)
    Preconditions: Failure strategy interfaces and ActorService exist
    Steps:
      1. Create RestartStrategy and StopStrategy implementations
      2. Run mvn compile
      3. Run mvn test -Dtest=SupervisionStrategyTest
      4. Verify all tests pass
    Expected Result: Compilation succeeds and all supervision tests pass
    Failure Indicators: Compilation errors, incorrect strategy behavior, test failures
    Evidence: .sisyphus/evidence/task-18-supervision-green.txt

  Scenario: Verify restart strategy properly handles actor failures
    Tool: Bash (mvn)
    Preconditions: Supervision strategies implemented
    Steps:
      1. Create actor that throws exceptions
      2. Apply restart strategy
      3. Verify actor is restarted after failure
    Expected Result: Restart strategy correctly handles actor failures
    Evidence: .sisyphus/evidence/task-18-supervision-restart.txt
  ```

  **Evidence to Capture**:
  - [ ] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [ ] Terminal output showing compilation and test results

  **Commit**: YES
  - Message: `feat(system): implement basic supervision strategies (restart/stop)`
  - Files: `src/main/java/me/kuuds/kactor/system/RestartStrategy.java`, `src/main/java/me/kuuds/kactor/system/StopStrategy.java`, `src/test/java/me/kuuds/kactor/system/SupervisionStrategyTest.java`
  - Pre-commit: `mvn test -Dtest=SupervisionStrategyTest`

- [x] 19. Implement RootActor and system initialization

  **What to do**:
  - Create RootActor.java class in src/main/java/me/kuuds/kactor/system/
  - Implement system initialization and root actor functionality
  - Handle system-level message processing and actor hierarchy
  - Integrate with DefaultActorSystem and ActorService
  - Create corresponding test file RootActorTest.java
  - Write tests and ensure they pass (GREEN phase)

  **Must NOT do**:
  - Do not implement complex actor hierarchy beyond basic root structure
  - Do not add system-level dependencies beyond core framework

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `deep`
    - Reason: System initialization and root actor implementation
  - **Skills**: [`git-master`]
    - `git-master`: For proper file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: The deep category is more appropriate for system-level complexity

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 3 (with Tasks 15-18, 20)
  - **Blocks**: System integration and end-to-end testing
  - **Blocked By**: Tasks 15-17 (system components)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - AGENTS.md mentions RootActor in system package
  - Requirements imply system initialization as part of ActorSystem
  - AGENTS.md line 52 - Actor lifecycle includes start, stop, onMessage, onTimer hooks

  **API/Type References** (contracts to implement against):
  - Actor interface from Task 4
  - DefaultActorSystem from Task 15
  - ActorService from Task 17
  - Java standard initialization patterns

  **WHY Each Reference Matters**:
  - AGENTS.md identifies RootActor as a key system component
  - System initialization is implied by ActorSystem requirements
  - Core interfaces define the contracts for root actor implementation
  - System components provide the integration context

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [ ] RootActor.java exists in system package
  - [ ] System initialization works correctly
  - [ ] Integrates properly with other system components
  - [ ] Tests pass for root actor functionality (GREEN phase)

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):**

  ```
  Scenario: Verify RootActor compiles and passes tests
    Tool: Bash (mvn)
    Preconditions: System components exist
    Steps:
      1. Create RootActor implementation
      2. Run mvn compile
      3. Run mvn test -Dtest=RootActorTest
      4. Verify all tests pass
    Expected Result: Compilation succeeds and all root actor tests pass
    Failure Indicators: Compilation errors, initialization issues, test failures
    Evidence: .sisyphus/evidence/task-19-rootactor-green.txt

  Scenario: Verify system initialization works correctly
    Tool: Bash (mvn)
    Preconditions: RootActor implementation created
    Steps:
      1. Initialize DefaultActorSystem
      2. Verify RootActor is created and started
      3. Test system-level message processing
    Expected Result: System initializes correctly with RootActor
    Evidence: .sisyphus/evidence/task-19-rootactor-init.txt
  ```

  **Evidence to Capture**:
  - [ ] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [ ] Terminal output showing compilation and test results

  **Commit**: YES
  - Message: `feat(system): implement RootActor and system initialization`
  - Files: `src/main/java/me/kuuds/kactor/system/RootActor.java`, `src/test/java/me/kuuds/kactor/system/RootActorTest.java`
  - Pre-commit: `mvn test -Dtest=RootActorTest`

- [x] 20. Implement timer/scheduling functionality

  **What to do**:
  - Create timer/scheduling functionality in ActorContext implementation
  - Implement onTimer hook support through delayed actor#tellSelf messages
  - Integrate with DefaultActorSystem and message processing
  - Create corresponding test file TimerFunctionalityTest.java
  - Write tests and ensure they pass (GREEN phase)

  **Must NOT do**:
  - Do not implement complex scheduling beyond basic delayed messages
  - Do not add external scheduling dependencies

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `unspecified-high`
    - Reason: Timer implementation with delayed message scheduling
  - **Skills**: [`git-master`]
    - `git-master`: For proper file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: Not needed for standard timer implementation

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 3 (with Tasks 15-19)
  - **Blocks**: Timer functionality testing
  - **Blocked By**: Tasks 15 (DefaultActorSystem), 4 (Actor interface)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - Requirements document section 4, line 53 - onTimer through delayed actor#tellSelf
  - Requirements document section 7, line 110 - onTimer based on actor#tellSelf delay
  - AGENTS.md line 52 - Actor lifecycle includes onTimer hook

  **API/Type References** (contracts to implement against):
  - Actor interface from Task 4
  - ActorContext interface from Task 5
  - DefaultActorSystem from Task 15
  - Java standard scheduling utilities (ScheduledExecutorService)

  **WHY Each Reference Matters**:
  - Requirements specify exact timer implementation approach (delayed tellSelf)
  - Actor interface defines the onTimer hook contract
  - ActorContext provides the timer access point
  - Standard Java scheduling utilities provide appropriate underlying implementation

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [ ] Timer functionality exists in ActorContext implementation
  - [ ] onTimer hook works through delayed tellSelf messages
  - [ ] Integrates properly with message processing
  - [ ] Tests pass for timer functionality (GREEN phase)

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):**

  ```
  Scenario: Verify timer functionality compiles and passes tests
    Tool: Bash (mvn)
    Preconditions: Actor and ActorContext interfaces exist
    Steps:
      1. Implement timer functionality in ActorContext
      2. Run mvn compile
      3. Run mvn test -Dtest=TimerFunctionalityTest
      4. Verify all tests pass
    Expected Result: Compilation succeeds and all timer tests pass
    Failure Indicators: Compilation errors, incorrect timing, test failures
    Evidence: .sisyphus/evidence/task-20-timer-green.txt

  Scenario: Verify onTimer hook works with delayed messages
    Tool: Bash (mvn)
    Preconditions: Timer functionality implemented
    Steps:
      1. Create actor with onTimer implementation
      2. Schedule delayed message with specific delay
      3. Verify onTimer is called after correct delay
    Expected Result: onTimer hook works correctly with delayed messages
    Evidence: .sisyphus/evidence/task-20-timer-delay.txt
  ```

  **Evidence to Capture**:
  - [ ] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [ ] Terminal output showing compilation and test results

  **Commit**: YES
  - Message: `feat(core): implement timer functionality with delayed messages`
  - Files: `src/main/java/me/kuuds/kactor/core/DefaultActorContext.java`, `src/test/java/me/kuuds/kactor/core/TimerFunctionalityTest.java`
  - Pre-commit: `mvn test -Dtest=TimerFunctionalityTest`

- [x] 21. Integration tests for end-to-end message flow

  **What to do**:
  - Create comprehensive integration tests covering end-to-end message flow
  - Test actor creation, message sending, processing, and lifecycle
  - Verify thread pool allocation and mailbox strategies work together
  - Test supervision strategies with error scenarios
  - Ensure all components integrate correctly

  **Must NOT do**:
  - Do not skip edge cases or error scenarios
  - Do not test components in isolation (this is integration testing)

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `deep`
    - Reason: Complex integration testing across multiple system components
  - **Skills**: [`git-master`]
    - `git-master`: For proper test file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: The deep category is more appropriate for integration complexity

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 4 (with Tasks 22-25)
  - **Blocks**: Final verification and documentation
  - **Blocked By**: Tasks 15-20 (all system implementations)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - Requirements document section 7 - Full MVP scope integration
  - AGENTS.md testing conventions and patterns

  **API/Type References** (contracts to implement against):
  - All implemented core and system components
  - JUnit 5 integration testing patterns

  **WHY Each Reference Matters**:
  - Requirements specify full MVP scope that needs integration testing
  - All system components must work together correctly
  - Integration tests verify the complete actor framework functionality

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [ ] Integration tests cover end-to-end message flow
  - [ ] All system components work together correctly
  - [ ] Tests pass for integration scenarios (GREEN phase)

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):**

  ```
  Scenario: Verify end-to-end message flow integration tests pass
    Tool: Bash (mvn)
    Preconditions: All system components implemented
    Steps:
      1. Create integration tests covering complete message flow
      2. Run mvn test -Dtest=IntegrationTest
      3. Verify all integration tests pass
    Expected Result: All integration tests pass successfully
    Failure Indicators: Test failures, integration issues, component mismatches
    Evidence: .sisyphus/evidence/task-21-integration-green.txt

  Scenario: Verify error scenarios work correctly in integration
    Tool: Bash (mvn)
    Preconditions: Integration tests created
    Steps:
      1. Run integration tests with error scenarios
      2. Verify supervision strategies handle errors correctly
      3. Test recovery and restart scenarios
    Expected Result: Error scenarios handled correctly by supervision
    Evidence: .sisyphus/evidence/task-21-integration-errors.txt
  ```

  **Evidence to Capture**:
  - [ ] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [ ] Terminal output showing test results

  **Commit**: YES
  - Message: `test(integration): add end-to-end message flow integration tests`
  - Files: `src/test/java/me/kuuds/kactor/integration/IntegrationTest.java`
  - Pre-commit: `mvn test -Dtest=IntegrationTest`

- [x] 22. Performance and concurrency tests

  **What to do**:
  - Create performance tests for message throughput and latency
  - Test concurrency with multiple actor types and high message loads
  - Verify thread pool allocation and mailbox performance under load
  - Measure performance against requirements (section 5, line 86)

  **Must NOT do**:
  - Do not skip performance testing (it's a non-functional requirement)
  - Do not test only happy paths (include stress testing)

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `deep`
    - Reason: Performance and concurrency testing with load scenarios
  - **Skills**: [`git-master`]
    - `git-master`: For proper test file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: The deep category is more appropriate for performance complexity

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 4 (with Tasks 21, 23-25)
  - **Blocks**: Final verification and performance validation
  - **Blocked By**: Tasks 15-20 (all system implementations)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - Requirements document section 5, line 86 - Performance targets (message throughput, latency)
  - Java standard performance testing patterns

  **API/Type References** (contracts to implement against):
  - All implemented system components
  - JUnit 5 performance testing utilities

  **WHY Each Reference Matters**:
  - Performance is a key non-functional requirement
  - Concurrency testing ensures thread pool and mailbox strategies work under load
  - Performance tests validate the framework meets requirements

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [ ] Performance tests measure message throughput and latency
  - [ ] Concurrency tests verify correct behavior under load
  - [ ] Tests pass for performance scenarios (GREEN phase)

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):**

  ```
  Scenario: Verify performance tests execute and meet basic thresholds
    Tool: Bash (mvn)
    Preconditions: All system components implemented
    Steps:
      1. Create performance tests for message throughput
      2. Run mvn test -Dtest=PerformanceTest
      3. Verify tests complete within reasonable time
    Expected Result: Performance tests execute successfully
    Failure Indicators: Test timeouts, performance bottlenecks, crashes
    Evidence: .sisyphus/evidence/task-22-performance-execution.txt

  Scenario: Verify concurrency tests handle high message loads
    Tool: Bash (mvn)
    Preconditions: Performance tests created
    Steps:
      1. Run concurrency tests with multiple actor types
      2. Verify thread pool allocation works correctly
      3. Test mailbox performance under overflow conditions
    Expected Result: Concurrency tests pass with correct behavior
    Evidence: .sisyphus/evidence/task-22-concurrency-load.txt
  ```

  **Evidence to Capture**:
  - [ ] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [ ] Terminal output showing test results and performance metrics

  **Commit**: YES
  - Message: `test(performance): add performance and concurrency tests`
  - Files: `src/test/java/me/kuuds/kactor/performance/PerformanceTest.java`
  - Pre-commit: `mvn test -Dtest=PerformanceTest`

- [x] 23. Error handling and supervision tests

  **What to do**:
  - Create comprehensive tests for error handling and supervision strategies
  - Test restart and stop strategies with various failure scenarios
  - Verify exception handling and error propagation
  - Test supervision in integration with other system components

  **Must NOT do**:
  - Do not skip error scenarios (supervision is a core requirement)
  - Do not test only successful paths

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `deep`
    - Reason: Comprehensive error handling and supervision testing
  - **Skills**: [`git-master`]
    - `git-master`: For proper test file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: The deep category is more appropriate for error handling complexity

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 4 (with Tasks 21-22, 24-25)
  - **Blocks**: Final verification and error handling validation
  - **Blocked By**: Tasks 18 (supervision strategies), 15-20 (system implementations)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - Requirements document section 4, line 78 - Supervision strategy requirements
  - User decision: "Yes, basic" for supervision strategies in MVP
  - AGENTS.md line 55 - Supervision strategy references

  **API/Type References** (contracts to implement against):
  - Supervision strategies from Task 18
  - ActorException hierarchy from Task 13
  - All system components

  **WHY Each Reference Matters**:
  - Supervision is a core requirement specified in the requirements
  - User decisions confirm basic supervision strategies for MVP
  - Error handling tests validate the supervision implementation

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [ ] Error handling tests cover supervision strategies
  - [ ] Restart and stop strategies work correctly
  - [ ] Tests pass for error scenarios (GREEN phase)

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):**

  ```
  Scenario: Verify supervision tests pass for restart strategy
    Tool: Bash (mvn)
    Preconditions: Supervision strategies implemented
    Steps:
      1. Create tests for restart strategy with actor failures
      2. Run mvn test -Dtest=SupervisionTest
      3. Verify restart strategy works correctly
    Expected Result: Restart strategy tests pass successfully
    Failure Indicators: Actor not restarted, incorrect error handling, test failures
    Evidence: .sisyphus/evidence/task-23-supervision-restart.txt

  Scenario: Verify supervision tests pass for stop strategy
    Tool: Bash (mvn)
    Preconditions: Supervision strategies implemented
    Steps:
      1. Create tests for stop strategy with actor failures
      2. Run mvn test -Dtest=SupervisionTest
      3. Verify stop strategy works correctly
    Expected Result: Stop strategy tests pass successfully
    Evidence: .sisyphus/evidence/task-23-supervision-stop.txt
  ```

  **Evidence to Capture**:
  - [ ] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [ ] Terminal output showing test results

  **Commit**: YES
  - Message: `test(supervision): add error handling and supervision tests`
  - Files: `src/test/java/me/kuuds/kactor/supervision/SupervisionTest.java`
  - Pre-commit: `mvn test -Dtest=SupervisionTest`

- [x] 24. Documentation and examples

  **What to do**:
  - Create comprehensive documentation for the actor framework
  - Add usage examples and API documentation
  - Update README.md with getting started guide
  - Document key concepts and architecture decisions

  **Must NOT do**:
  - Do not skip documentation (it's essential for framework adoption)
  - Do not write generic documentation (focus on specific framework features)

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `writing`
    - Reason: Technical documentation and example creation
  - **Skills**: [`git-master`]
    - `git-master`: For proper documentation file creation and git workflow
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: Not needed for documentation writing

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 4 (with Tasks 21-23, 25)
  - **Blocks**: Final verification and framework completion
  - **Blocked By**: Tasks 15-23 (all implementations and tests)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - Requirements document structure and content
  - Existing README.md format and style
  - AGENTS.md documentation conventions

  **API/Type References** (contracts to implement against):
  - All implemented framework components
  - JavaDoc conventions for API documentation

  **WHY Each Reference Matters**:
  - Documentation is essential for framework usability
  - Examples help users understand how to use the framework
  - Good documentation follows the existing project conventions

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [ ] Documentation covers all framework features
  - [ ] Usage examples are correct and working
  - [ ] README.md includes getting started guide

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):**

  ```
  Scenario: Verify documentation files exist and are well-structured
    Tool: Bash (ls)
    Preconditions: Framework implementation complete
    Steps:
      1. Create documentation files and examples
      2. Verify files exist in correct locations
      3. Check documentation structure and content
    Expected Result: Documentation files exist and are properly structured
    Failure Indicators: Missing files, poor structure, incomplete content
    Evidence: .sisyphus/evidence/task-24-documentation-structure.txt

  Scenario: Verify usage examples compile and work correctly
    Tool: Bash (mvn)
    Preconditions: Documentation created
    Steps:
      1. Create example code that uses the framework
      2. Compile and run examples
      3. Verify examples work as documented
    Expected Result: Examples compile and work correctly
    Evidence: .sisyphus/evidence/task-24-documentation-examples.txt
  ```

  **Evidence to Capture**:
  - [ ] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [ ] File listings and compilation output

  **Commit**: YES
  - Message: `docs: add comprehensive documentation and examples`
  - Files: `README.md`, `docs/usage-guide.md`, `examples/`
  - Pre-commit: `ls -la docs/ examples/`

- [x] 25. Final verification and cleanup

  **What to do**:
  - Run final verification of all requirements from section 7
  - Clean up any remaining TODOs or incomplete implementations
  - Ensure all tests pass and build succeeds
  - Prepare final commit with complete framework implementation

  **Must NOT do**:
  - Do not skip final verification (ensures MVP completeness)
  - Do not leave incomplete implementations or failing tests

  **Recommended Agent Profile**:
  > Select category + skills based on task domain. Justify each choice.
  - **Category**: `git`
    - Reason: Final verification, cleanup, and git operations
  - **Skills**: [`git-master`]
    - `git-master`: For proper git workflow and final commit
  - **Skills Evaluated but Omitted**:
    - `ultrabrain`: Not needed for verification and cleanup

  **Parallelization**:
  - **Can Run In Parallel**: NO
  - **Parallel Group**: Wave 4 (final task)
  - **Blocks**: Final verification wave
  - **Blocked By**: Tasks 21-24 (all testing and documentation)

  **References** (CRITICAL - Be Exhaustive):

  **Pattern References** (existing code to follow):
  - Requirements document section 7 - MVP scope checklist
  - AGENTS.md final verification conventions

  **API/Type References** (contracts to implement against):
  - All implemented framework components
  - Maven build and test commands

  **WHY Each Reference Matters**:
  - Final verification ensures all MVP requirements are met
  - Cleanup ensures no incomplete or broken code remains
  - Final commit represents the complete framework implementation

  **Acceptance Criteria**:

  **If TDD (tests enabled):**
  - [ ] All requirements from section 7 are implemented
  - [ ] All tests pass (mvn test succeeds)
  - [ ] Build succeeds (mvn compile succeeds)
  - [ ] No incomplete implementations or TODOs remain

  **QA Scenarios (MANDATORY — task is INCOMPLETE without these):**

  ```
  Scenario: Verify final build and test suite passes completely
    Tool: Bash (mvn)
    Preconditions: All implementation and testing complete
    Steps:
      1. Run mvn clean compile
      2. Run mvn test
      3. Verify both commands succeed with exit code 0
    Expected Result: Build and all tests pass successfully
    Failure Indicators: Compilation errors, test failures, build issues
    Evidence: .sisyphus/evidence/task-25-final-build-test.txt

  Scenario: Verify all MVP requirements from section 7 are implemented
    Tool: Bash (grep)
    Preconditions: Final implementation complete
    Steps:
      1. Check requirements document section 7 items
      2. Verify each item is implemented in code
      3. Confirm no missing requirements
    Expected Result: All MVP requirements are implemented
    Evidence: .sisyphus/evidence/task-25-mvp-requirements.txt
  ```

  **Evidence to Capture**:
  - [ ] Each evidence file named: task-{N}-{scenario-slug}.{ext}
  - [ ] Terminal output showing build and test results

  **Commit**: YES
  - Message: `feat: complete actor framework MVP implementation`
  - Files: All framework files
  - Pre-commit: `mvn clean test`

---

## Final Verification Wave (MANDATORY — after ALL implementation tasks)

> 4 review agents run in PARALLEL. ALL must APPROVE. Rejection → fix → re-run.

- [x] F1. **Plan Compliance Audit** — `oracle`
  Read the plan end-to-end. For each "Must Have": verify implementation exists (read file, curl endpoint, run command). For each "Must NOT Have": search codebase for forbidden patterns — reject with file:line if found. Check evidence files exist in .sisyphus/evidence/. Compare deliverables against plan.
  Output: `Must Have [N/N] | Must NOT Have [N/N] | Tasks [N/N] | VERDICT: APPROVE/REJECT`

- [x] F2. **Code Quality Review** — `unspecified-high`
  Run `mvn compile` + linter + `mvn test`. Review all changed files for: `as any`/`@ts-ignore`, empty catches, console.log in prod, commented-out code, unused imports. Check AI slop: excessive comments, over-abstraction, generic names (data/result/item/temp).
  Output: `Build [PASS/FAIL] | Lint [PASS/FAIL] | Tests [N pass/N fail] | Files [N clean/N issues] | VERDICT`

- [x] F3. **Real Manual QA** — `unspecified-high`
  Start from clean state. Execute EVERY QA scenario from EVERY task — follow exact steps, capture evidence. Test cross-task integration (features working together, not isolation). Test edge cases: empty state, invalid input, rapid actions. Save to `.sisyphus/evidence/final-qa/`.
  Output: `Scenarios [N/N pass] | Integration [N/N] | Edge Cases [N tested] | VERDICT`

- [x] F4. **Scope Fidelity Check** — `deep`
  For each task: read "What to do", read actual diff (git log/diff). Verify 1:1 — everything in spec was built (no missing), nothing beyond spec was built (no creep). Check "Must NOT do" compliance. Detect cross-task contamination: Task N touching Task M's files. Flag unaccounted changes.
  Output: `Tasks [N/N compliant] | Contamination [CLEAN/N issues] | Unaccounted [CLEAN/N files] | VERDICT`

---

## Commit Strategy

- **1**: `build(deps): add JUnit 5 and Mockito test dependencies` — pom.xml, mvn clean compile
- **2**: `feat(core): add ActorId interface with TDD tests` — src/main/java/me/kuuds/kactor/core/ActorId.java, src/test/java/me/kuuds/kactor/core/ActorIdTest.java, mvn compile
- **3**: `feat(core): add ActorRef interface with TDD tests` — src/main/java/me/kuuds/kactor/core/ActorRef.java, src/test/java/me/kuuds/kactor/core/ActorRefTest.java, mvn compile
- **4**: `feat(core): add Actor interface with lifecycle hooks and TDD tests` — src/main/java/me/kuuds/kactor/core/Actor.java, src/test/java/me/kuuds/kactor/core/ActorTest.java, mvn compile
- **5**: `feat(core): add ActorContext interface with TDD tests` — src/main/java/me/kuuds/kactor/core/ActorContext.java, src/test/java/me/kuuds/kactor/core/ActorContextTest.java, mvn compile
- **6**: `feat(core): add ActorSystem interface with TDD tests` — src/main/java/me/kuuds/kactor/core/ActorSystem.java, src/test/java/me/kuuds/kactor/core/ActorSystemTest.java, mvn compile
- **7**: `feat(core): add ActorMessage and DeliveryOptions interfaces with TDD tests` — src/main/java/me/kuuds/kactor/core/ActorMessage.java, src/main/java/me/kuuds/kactor/core/DeliveryOptions.java, src/test/java/me/kuuds/kactor/core/ActorMessageTest.java, src/test/java/me/kuuds/kactor/core/DeliveryOptionsTest.java, mvn compile
- **8**: `feat(core): implement ActorId UUID and String implementations` — src/main/java/me/kuuds/kactor/core/StringActorId.java, src/main/java/me/kuuds/kactor/core/UUIDActorId.java, src/test/java/me/kuuds/kactor/core/ActorIdTest.java, mvn test -Dtest=ActorIdTest
- **9**: `feat(core): implement ActorMessage with JSON header serialization` — src/main/java/me/kuuds/kactor/core/ActorMessageImpl.java, src/test/java/me/kuuds/kactor/core/ActorMessageTest.java, mvn test -Dtest=ActorMessageTest
- **10**: `feat(core): implement DeliveryOptions with timeout and priority` — src/main/java/me/kuuds/kactor/core/DeliveryOptionsImpl.java, src/test/java/me/kuuds/kactor/core/DeliveryOptionsTest.java, mvn test -Dtest=DeliveryOptionsTest
- **11**: `feat(core): create AbstractActor base class with lifecycle management` — src/main/java/me/kuuds/kactor/core/AbstractActor.java, src/test/java/me/kuuds/kactor/core/AbstractActorTest.java, mvn test -Dtest=AbstractActorTest
- **12**: `feat(core): implement mailbox strategies with discard-oldest policy` — src/main/java/me/kuuds/kactor/core/ActorMailbox.java, src/main/java/me/kuuds/kactor/core/BoundedMailbox.java, src/main/java/me/kuuds/kactor/core/UnboundedMailbox.java, src/test/java/me/kuuds/kactor/core/ActorMailboxTest.java, mvn test -Dtest=ActorMailboxTest
- **13**: `feat(core): create ActorException hierarchy` — src/main/java/me/kuuds/kactor/core/ActorException.java, src/main/java/me/kuuds/kactor/core/ActorNotRegisteredException.java, src/test/java/me/kuuds/kactor/core/ActorExceptionTest.java, mvn test -Dtest=ActorExceptionTest
- **14**: `feat(core): create failure strategy interfaces with TDD tests` — src/main/java/me/kuuds/kactor/core/InitFailureStrategy.java, src/main/java/me/kuuds/kactor/core/ProcessFailureStrategy.java, src/test/java/me/kuuds/kactor/core/InitFailureStrategyTest.java, src/test/java/me/kuuds/kactor/core/ProcessFailureStrategyTest.java, mvn compile
- **15**: `feat(system): implement DefaultActorSystem with thread pool management` — src/main/java/me/kuuds/kactor/system/DefaultActorSystem.java, src/test/java/me/kuuds/kactor/system/DefaultActorSystemTest.java, mvn test -Dtest=DefaultActorSystemTest
- **16**: `feat(system): implement MessageProcessor with ordering guarantees` — src/main/java/me/kuuds/kactor/system/MessageProcessor.java, src/test/java/me/kuuds/kactor/system/MessageProcessorTest.java, mvn test -Dtest=MessageProcessorTest
- **17**: `feat(system): implement ActorService for lifecycle management` — src/main/java/me/kuuds/kactor/system/ActorService.java, src/main/java/me/kuuds/kactor/system/DefaultActorService.java, src/test/java/me/kuuds/kactor/system/ActorServiceTest.java, mvn test -Dtest=ActorServiceTest
- **18**: `feat(system): implement basic supervision strategies (restart/stop)` — src/main/java/me/kuuds/kactor/system/RestartStrategy.java, src/main/java/me/kuuds/kactor/system/StopStrategy.java, src/test/java/me/kuuds/kactor/system/SupervisionStrategyTest.java, mvn test -Dtest=SupervisionStrategyTest
- **19**: `feat(system): implement RootActor and system initialization` — src/main/java/me/kuuds/kactor/system/RootActor.java, src/test/java/me/kuuds/kactor/system/RootActorTest.java, mvn test -Dtest=RootActorTest
- **20**: `feat(core): implement timer functionality with delayed messages` — src/main/java/me/kuuds/kactor/core/DefaultActorContext.java, src/test/java/me/kuuds/kactor/core/TimerFunctionalityTest.java, mvn test -Dtest=TimerFunctionalityTest
- **21**: `test(integration): add end-to-end message flow integration tests` — src/test/java/me/kuuds/kactor/integration/IntegrationTest.java, mvn test -Dtest=IntegrationTest
- **22**: `test(performance): add performance and concurrency tests` — src/test/java/me/kuuds/kactor/performance/PerformanceTest.java, mvn test -Dtest=PerformanceTest
- **23**: `test(supervision): add error handling and supervision tests` — src/test/java/me/kuuds/kactor/supervision/SupervisionTest.java, mvn test -Dtest=SupervisionTest
- **24**: `docs: add comprehensive documentation and examples` — README.md, docs/usage-guide.md, examples/, ls -la docs/ examples/
- **25**: `feat: complete actor framework MVP implementation` — All framework files, mvn clean test

---

## Success Criteria

### Verification Commands
```bash
mvn clean compile  # Expected: BUILD SUCCESS
mvn test           # Expected: All tests pass
```

### Final Checklist
- [x] All "Must Have" present
- [x] All "Must NOT Have" absent
- [x] All tests pass
- [x] Documentation complete
- [x] MVP scope from requirements section 7 fully implemented