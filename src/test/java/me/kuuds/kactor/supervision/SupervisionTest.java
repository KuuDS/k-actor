package me.kuuds.kactor.supervision;

import me.kuuds.kactor.core.*;
import me.kuuds.kactor.system.*;
import org.junit.jupiter.api.*;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class SupervisionTest {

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
            try {
                testDispatcher.awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    @Test
    void handleInitFailure_withRetryImmediatelyStrategy_actorStaysAlive() throws Exception {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        AtomicInteger initAttempts = new AtomicInteger(0);

        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("retry-immediately-1");
            }

            @Override
            public Actor createActor() {
                return new AbstractActor() {
                    @Override
                    public boolean process(ActorMsg msg) {
                        return false;
                    }

                    @Override
                    public void start(ActorContext context) throws ActorException {
                        initAttempts.incrementAndGet();
                        throw new ActorException("Init failed", null);
                    }

                    @Override
                    public InitFailureStrategy onInitFailure(int attempt, Throwable t) {
                        return InitFailureStrategy.retryImmediately();
                    }
                };
            }
        };

        actorService.createRootActor("app-dispatcher", creator);
        actorService.handleInitFailure(new StringActorId("retry-immediately-1"), InitFailureStrategy.retryImmediately(), 1);

        ActorRef retrieved = actorService.getActor(new StringActorId("retry-immediately-1"));
        assertNotNull(retrieved, "Actor should exist after retry immediately (retry keeps actor alive)");
        // Init is called multiple times due to retryImmediately behavior in ActorMailbox
        // The key behavior is that the actor stays alive after multiple retry attempts
        assertTrue(initAttempts.get() >= 1, "Init should have been called at least once due to retry immediately");
    }

    @Test
    void handleInitFailure_withStopStrategy_stopsActor() throws Exception {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        AtomicInteger initAttempts = new AtomicInteger(0);

        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("stop-fail-1");
            }

            @Override
            public Actor createActor() {
                return new AbstractActor() {
                    @Override
                    public boolean process(ActorMsg msg) {
                        return false;
                    }

                    @Override
                    public void start(ActorContext context) throws ActorException {
                        initAttempts.incrementAndGet();
                        throw new ActorException("Init failed", null);
                    }

                    @Override
                    public InitFailureStrategy onInitFailure(int attempt, Throwable t) {
                        return InitFailureStrategy.stop();
                    }
                };
            }
        };

        actorService.createRootActor("app-dispatcher", creator);
        actorService.handleInitFailure(new StringActorId("stop-fail-1"), InitFailureStrategy.stop(), 1);

        assertNull(actorService.getActor(new StringActorId("stop-fail-1")), "Actor should be stopped");
        assertEquals(1, initAttempts.get(), "Init should only be called once with stop strategy");
    }

    @Test
    void handleInitFailure_withRetryWithDelay_strategySchedulesRetry() throws Exception {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("retry-delay-1");
            }

            @Override
            public Actor createActor() {
                return new AbstractActor() {
                    @Override
                    public boolean process(ActorMsg msg) {
                        return false;
                    }

                    @Override
                    public void start(ActorContext context) throws ActorException {
                        throw new ActorException("Init failed", null);
                    }

                    @Override
                    public InitFailureStrategy onInitFailure(int attempt, Throwable t) {
                        return InitFailureStrategy.retryWithDelay(50);
                    }
                };
            }
        };

        actorService.createRootActor("app-dispatcher", creator);
        actorService.handleInitFailure(new StringActorId("retry-delay-1"), InitFailureStrategy.retryWithDelay(50), 1);

        assertNotNull(actorService.getActor(new StringActorId("retry-delay-1")), "Actor should exist after retry with delay");
        Thread.sleep(100);
        assertNotNull(actorService.getActor(new StringActorId("retry-delay-1")), "Actor should still exist after scheduled retry");
    }

    @Test
    void handleProcessFailure_withStopStrategy_stopsActor() throws Exception {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("process-stop-1");
            }

            @Override
            public Actor createActor() {
                return new AbstractActor() {
                    @Override
                    public boolean process(ActorMsg msg) {
                        throw new RuntimeException("Process failed");
                    }

                    @Override
                    public <T> boolean onMessage(ActorMessage<T> message) {
                        return true;
                    }

                    @Override
                    public ProcessFailureStrategy onProcessFailure(ActorMsg msg, Throwable t) {
                        return ProcessFailureStrategy.stop();
                    }
                };
            }
        };

        actorService.createRootActor("app-dispatcher", creator);
        actorService.handleProcessFailure(new StringActorId("process-stop-1"), ProcessFailureStrategy.stop());

        assertNull(actorService.getActor(new StringActorId("process-stop-1")), "Actor should be stopped after process failure");
    }

    @Test
    void handleProcessFailure_withResumeStrategy_actorStaysAlive() throws Exception {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        AtomicInteger failureCount = new AtomicInteger(0);

        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("process-resume-1");
            }

            @Override
            public Actor createActor() {
                return new AbstractActor() {
                    @Override
                    public boolean process(ActorMsg msg) {
                        failureCount.incrementAndGet();
                        throw new RuntimeException("Process failed");
                    }

                    @Override
                    public ProcessFailureStrategy onProcessFailure(ActorMsg msg, Throwable t) {
                        return ProcessFailureStrategy.resume();
                    }
                };
            }
        };

        actorService.createRootActor("app-dispatcher", creator);
        
        // Send a message to trigger processing and failure
        ActorRef actorRef = actorService.getActor(new StringActorId("process-resume-1"));
        actorRef.tell(new ActorMsg() {
            @Override
            public String getMsgType() {
                return "test-failure-msg";
            }
        });
        
        // Wait for processing to complete
        Thread.sleep(100);
        
        // Now handle the failure with resume strategy
        actorService.handleProcessFailure(new StringActorId("process-resume-1"), ProcessFailureStrategy.resume());
        
        assertNotNull(actorService.getActor(new StringActorId("process-resume-1")), "Actor should exist after resume strategy");
        assertTrue(failureCount.get() >= 1, "Process failure should have been triggered");
    }

    @Test
    void actorInitialization_failureWithStopTerminatesActor() throws Exception {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        AtomicInteger initAttempts = new AtomicInteger(0);

        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("init-stop-integration-1");
            }

            @Override
            public Actor createActor() {
                return new AbstractActor() {
                    @Override
                    public boolean process(ActorMsg msg) {
                        return false;
                    }

                    @Override
                    public void start(ActorContext context) throws ActorException {
                        initAttempts.incrementAndGet();
                        throw new ActorException("Init always fails", null);
                    }

                    @Override
                    public InitFailureStrategy onInitFailure(int attempt, Throwable t) {
                        return InitFailureStrategy.stop();
                    }
                };
            }
        };

        actorService.createRootActor("app-dispatcher", creator);
        actorService.handleInitFailure(new StringActorId("init-stop-integration-1"), InitFailureStrategy.stop(), 1);

        assertNull(actorService.getActor(new StringActorId("init-stop-integration-1")), "Actor should be terminated");
        assertEquals(1, initAttempts.get(), "Init should be called once with stop strategy");
    }

    @Test
    void errorPropagation_initFailure_preservesExceptionType() throws Exception {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        AtomicReference<Class<?>> caughtExceptionType = new AtomicReference<>();

        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("error-prop-init-1");
            }

            @Override
            public Actor createActor() {
                return new AbstractActor() {
                    @Override
                    public boolean process(ActorMsg msg) {
                        return false;
                    }

                    @Override
                    public void start(ActorContext context) throws ActorException {
                        throw new ActorException("Custom init error", null);
                    }

                    @Override
                    public InitFailureStrategy onInitFailure(int attempt, Throwable t) {
                        caughtExceptionType.set(t.getClass());
                        return InitFailureStrategy.stop();
                    }
                };
            }
        };

        actorService.createRootActor("app-dispatcher", creator);
        actorService.handleInitFailure(new StringActorId("error-prop-init-1"), InitFailureStrategy.stop(), 1);

        assertEquals(ActorException.class, caughtExceptionType.get(), "Exception type should be preserved");
    }

    @Test
    void initFailureStrategy_retryImmediately_returnsCorrectStrategy() {
        InitFailureStrategy strategy = InitFailureStrategy.retryImmediately();
        assertFalse(strategy.isStop(), "retryImmediately should not stop");
        assertEquals(0, strategy.getRetryDelay(), "retryImmediately should have 0 delay");
    }

    @Test
    void initFailureStrategy_retryWithDelay_returnsCorrectStrategy() {
        InitFailureStrategy strategy = InitFailureStrategy.retryWithDelay(100);
        assertFalse(strategy.isStop(), "retryWithDelay should not stop");
        assertEquals(100, strategy.getRetryDelay(), "retryWithDelay should have 100ms delay");
    }

    @Test
    void initFailureStrategy_stop_returnsCorrectStrategy() {
        InitFailureStrategy strategy = InitFailureStrategy.stop();
        assertTrue(strategy.isStop(), "stop should stop");
        assertEquals(0, strategy.getRetryDelay(), "stop should have 0 delay");
    }

    @Test
    void processFailureStrategy_stop_returnsCorrectStrategy() {
        ProcessFailureStrategy strategy = ProcessFailureStrategy.stop();
        assertTrue(strategy.isStop(), "stop should stop");
    }

    @Test
    void processFailureStrategy_resume_returnsCorrectStrategy() {
        ProcessFailureStrategy strategy = ProcessFailureStrategy.resume();
        assertFalse(strategy.isStop(), "resume should not stop");
    }
}
