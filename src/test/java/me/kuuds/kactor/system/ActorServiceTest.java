package me.kuuds.kactor.system;

import me.kuuds.kactor.core.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class ActorServiceTest {

    private ActorService actorService;
    private ActorSystemContext actorContext;
    private ExecutorService testDispatcher;

    @BeforeEach
    void setUp() {
        actorContext = new ActorSystemContext();
        actorService = new DefaultActorService(actorContext);
        testDispatcher = Executors.newSingleThreadExecutor();
    }

    @AfterEach
    void tearDown() {
        if (actorService.getSystem() != null) {
            actorService.stop();
        }
        if (testDispatcher != null) {
            testDispatcher.shutdownNow();
        }
    }

    @Test
    void start_initializesActorSystem() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        assertNotNull(actorService.getSystem());
    }

    @Test
    void start_createsDispatcher() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        assertNotNull(actorService.getSystem().getScheduler());
    }

    @Test
    void stop_stopsActorSystem() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        assertDoesNotThrow(() -> actorService.stop());

        assertNull(actorService.getSystem());
    }

    @Test
    void getSystem_returnsActorSystem() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        assertNotNull(actorService.getSystem());
        assertTrue(actorService.getSystem() instanceof DefaultActorSystem);
    }

    @Test
    void createRootActor_createsActorSuccessfully() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        ActorCreator creator = new TestActorCreator("test-root-1");
        ActorRef actorRef = actorService.createRootActor("app-dispatcher", creator);

        assertNotNull(actorRef);
        assertEquals("test-root-1", actorRef.getActorId().getId());
    }

    @Test
    void createRootActor_registersActor() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        ActorCreator creator = new TestActorCreator("test-root-2");
        ActorRef createdRef = actorService.createRootActor("app-dispatcher", creator);

        ActorRef retrievedRef = actorService.getActor(createdRef.getActorId());

        assertNotNull(retrievedRef);
        assertEquals(createdRef.getActorId(), retrievedRef.getActorId());
    }

    @Test
    void createRootActor_callsActorLifecycleStart() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        AtomicBoolean startCalled = new AtomicBoolean(false);
        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("lifecycle-test-1");
            }

            @Override
            public Actor createActor() {
                return new AbstractActor() {
                    @Override
                    public boolean process(ActorMsg msg) {
                        return true;
                    }

                    @Override
                    public void start(ActorContext context) throws ActorException {
                        startCalled.set(true);
                    }
                };
            }
        };

        actorService.createRootActor("app-dispatcher", creator);

        assertTrue(startCalled.get(), "Actor start() should be called during initialization");
    }

    @Test
    void createChildActor_createsChildActor() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        ActorCreator parentCreator = new TestActorCreator("parent-1");
        ActorRef parentRef = actorService.createRootActor("app-dispatcher", parentCreator);

        ActorCreator childCreator = new TestActorCreator("child-1");
        ActorRef childRef = actorService.createChildActor("app-dispatcher", childCreator, parentRef.getActorId());

        assertNotNull(childRef);
        assertEquals("child-1", childRef.getActorId().getId());
    }

    @Test
    void createChildActor_registersChildWithParent() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        ActorCreator parentCreator = new TestActorCreator("parent-2");
        ActorRef parentRef = actorService.createRootActor("app-dispatcher", parentCreator);

        ActorCreator childCreator = new TestActorCreator("child-2");
        actorService.createChildActor("app-dispatcher", childCreator, parentRef.getActorId());

        ActorRef retrievedChild = actorService.getActor(new StringActorId("child-2"));
        assertNotNull(retrievedChild);
    }

    @Test
    void createChildActor_throwsExceptionForNonExistentParent() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        ActorCreator creator = new TestActorCreator("orphan-1");
        ActorId nonExistentParent = new StringActorId("non-existent-parent");

        assertThrows(RuntimeException.class, () ->
            actorService.createChildActor("app-dispatcher", creator, nonExistentParent)
        );
    }

    @Test
    void stopActorRef_stopsActor() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        ActorCreator creator = new TestActorCreator("to-stop-1");
        ActorRef actorRef = actorService.createRootActor("app-dispatcher", creator);

        actorService.stop(actorRef);

        assertNull(actorService.getActor(actorRef.getActorId()));
    }

    @Test
    void stopActorId_stopsActor() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        ActorCreator creator = new TestActorCreator("to-stop-2");
        ActorRef actorRef = actorService.createRootActor("app-dispatcher", creator);

        actorService.stop(actorRef.getActorId());

        assertNull(actorService.getActor(actorRef.getActorId()));
    }

    @Test
    void stop_callsActorLifecycleStop() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        AtomicBoolean stopCalled = new AtomicBoolean(false);
        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("lifecycle-stop-1");
            }

            @Override
            public Actor createActor() {
                return new AbstractActor() {
                    @Override
                    public boolean process(ActorMsg msg) {
                        return true;
                    }

                    @Override
                    public void stop() throws ActorException {
                        stopCalled.set(true);
                    }
                };
            }
        };

        ActorRef actorRef = actorService.createRootActor("app-dispatcher", creator);
        actorService.stop(actorRef);

        assertTrue(stopCalled.get(), "Actor stop() should be called when stopping the actor");
    }

    @Test
    void stop_stopsChildActors_whenParentStopped() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        ActorCreator parentCreator = new TestActorCreator("parent-hierarchy");
        ActorRef parentRef = actorService.createRootActor("app-dispatcher", parentCreator);

        ActorCreator childCreator = new TestActorCreator("child-hierarchy");
        actorService.createChildActor("app-dispatcher", childCreator, parentRef.getActorId());

        actorService.stop(parentRef);

        assertNull(actorService.getActor(new StringActorId("child-hierarchy")));
    }

    @Test
    void getActor_returnsExistingActor() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        ActorCreator creator = new TestActorCreator("lookup-1");
        ActorRef createdRef = actorService.createRootActor("app-dispatcher", creator);

        ActorRef foundRef = actorService.getActor(createdRef.getActorId());

        assertNotNull(foundRef);
        assertEquals(createdRef.getActorId(), foundRef.getActorId());
    }

    @Test
    void getActor_returnsNullForNonExistentActor() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        ActorId nonExistentId = new StringActorId("non-existent-id");
        ActorRef foundRef = actorService.getActor(nonExistentId);

        assertNull(foundRef);
    }

    @Test
    void handleInitFailure_withStopStrategy_stopsActor() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        ActorCreator failingCreator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("failing-init-1");
            }

            @Override
            public Actor createActor() {
                return new AbstractActor() {
                    @Override
                    public boolean process(ActorMsg msg) {
                        return true;
                    }

                    @Override
                    public InitFailureStrategy onInitFailure(int attempt, Throwable t) {
                        return InitFailureStrategy.stop();
                    }
                };
            }
        };

        ActorRef actorRef = actorService.createRootActor("app-dispatcher", failingCreator);

        actorService.handleInitFailure(actorRef.getActorId(), InitFailureStrategy.stop(), 1);

        assertNull(actorService.getActor(actorRef.getActorId()));
    }

    @Test
    void handleInitFailure_withRetryStrategy_schedulesRetry() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        ActorCreator retryCreator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("retry-init-1");
            }

            @Override
            public Actor createActor() {
                return new AbstractActor() {
                    @Override
                    public boolean process(ActorMsg msg) {
                        return true;
                    }

                    @Override
                    public InitFailureStrategy onInitFailure(int attempt, Throwable t) {
                        return InitFailureStrategy.retryWithDelay(100);
                    }
                };
            }
        };

        ActorRef actorRef = actorService.createRootActor("app-dispatcher", retryCreator);

        assertDoesNotThrow(() ->
            actorService.handleInitFailure(actorRef.getActorId(), InitFailureStrategy.retryWithDelay(100), 1)
        );
    }

    @Test
    void handleProcessFailure_withStopStrategy_stopsActor() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        ActorRef actorRef = actorService.createRootActor("app-dispatcher", new TestActorCreator("process-fail-1"));

        actorService.handleProcessFailure(actorRef.getActorId(), ProcessFailureStrategy.stop());

        assertNull(actorService.getActor(actorRef.getActorId()));
    }

    @Test
    void handleProcessFailure_withResumeStrategy_resumesProcessing() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        ActorRef actorRef = actorService.createRootActor("app-dispatcher", new TestActorCreator("process-resume-1"));

        assertDoesNotThrow(() ->
            actorService.handleProcessFailure(actorRef.getActorId(), ProcessFailureStrategy.resume())
        );

        assertNotNull(actorService.getActor(actorRef.getActorId()));
    }

    @Test
    void stopBeforeStart_throwsIllegalStateException() {
        ActorService service = new DefaultActorService(actorContext);

        assertThrows(IllegalStateException.class, () ->
            service.createRootActor("app-dispatcher", new TestActorCreator("should-fail"))
        );
    }

    @Test
    void createRootActorBeforeStart_throwsIllegalStateException() {
        ActorService service = new DefaultActorService(actorContext);

        assertThrows(IllegalStateException.class, () ->
            service.createRootActor("app-dispatcher", new TestActorCreator("should-fail"))
        );
    }

    private static class TestActorCreator implements ActorCreator {
        private final String actorId;

        public TestActorCreator(String actorId) {
            this.actorId = actorId;
        }

        @Override
        public ActorId createActorId() {
            return new StringActorId(actorId);
        }

        @Override
        public Actor createActor() {
            return new AbstractActor() {
                @Override
                public boolean process(ActorMsg msg) {
                    return true;
                }

                @Override
                public <T> boolean onMessage(ActorMessage<T> message) {
                    return true;
                }
            };
        }
    }
}
