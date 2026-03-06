package me.kuuds.kactor.integration;

import me.kuuds.kactor.core.*;
import me.kuuds.kactor.system.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for end-to-end message flow in the K-Actor framework.
 */
class IntegrationTest {

    private ActorSystemOptions options;
    private DefaultActorSystem system;
    private ActorService actorService;

    @BeforeEach
    void setUp() {
        options = new ActorSystemOptions(20, 4, 3);
        ActorSystemContext context = new ActorSystemContext();
        actorService = new DefaultActorService(context);
        system = new DefaultActorSystem(options);
    }

    @AfterEach
    void tearDown() {
        if (actorService != null) {
            actorService.stop();
        }
        if (system != null) {
            system.stop();
        }
    }

    @Test
    void completeMessageFlow() throws InterruptedException {
        actorService.start(options);
        system.createDispatcher("test-dispatcher", 
            java.util.concurrent.Executors.newSingleThreadExecutor());

        AtomicBoolean messageReceived = new AtomicBoolean(false);
        AtomicInteger messageCount = new AtomicInteger(0);

        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("test-actor");
            }

            @Override
            public Actor createActor() {
                return new AbstractActor() {
                    @Override
                    public boolean process(ActorMsg msg) {
                        return onMessage(ActorMessage.<Object>builder()
                            .body(msg)
                            .build());
                    }

                    @Override
                    public <T> boolean onMessage(ActorMessage<T> message) {
                        messageReceived.set(true);
                        messageCount.incrementAndGet();
                        return true;
                    }
                };
            }
        };

        ActorRef actorRef = system.createRootActor("test-dispatcher", creator);
        assertNotNull(actorRef, "Actor should be created");

        actorRef.tell(ActorMessage.<String>builder()
            .body("test-message")
            .build());

        Thread.sleep(100);

        assertTrue(messageReceived.get(), "Message should be received");
        assertEquals(1, messageCount.get(), "Should receive exactly one message");
    }

    @Test
    void actorLifecycle() throws InterruptedException {
        actorService.start(options);
        system.createDispatcher("lifecycle-dispatcher",
            java.util.concurrent.Executors.newSingleThreadExecutor());

        AtomicBoolean startCalled = new AtomicBoolean(false);
        AtomicBoolean messageReceived = new AtomicBoolean(false);
        AtomicBoolean stopCalled = new AtomicBoolean(false);

        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("lifecycle-actor");
            }

            @Override
            public Actor createActor() {
                return new AbstractActor() {
                    @Override
                    public boolean process(ActorMsg msg) {
                        return onMessage(ActorMessage.<Object>builder()
                            .body(msg)
                            .build());
                    }

                    @Override
                    public void start(ActorContext context) throws ActorException {
                        startCalled.set(true);
                        super.start(context);
                    }

                    @Override
                    public <T> boolean onMessage(ActorMessage<T> message) {
                        messageReceived.set(true);
                        return true;
                    }

                    @Override
                    public void stop() throws ActorException {
                        stopCalled.set(true);
                        super.stop();
                    }
                };
            }
        };

        ActorRef actorRef = system.createRootActor("lifecycle-dispatcher", creator);
        Thread.sleep(50);

        actorRef.tell(ActorMessage.<String>builder()
            .body("test")
            .build());
        Thread.sleep(50);

        system.stop(actorRef.getActorId());
        Thread.sleep(50);

        assertTrue(startCalled.get(), "start() should be called");
        assertTrue(messageReceived.get(), "Message should be received before stop");
        assertTrue(stopCalled.get(), "stop() should be called");
    }

    @Test
    void multipleActorsCommunication() throws InterruptedException {
        actorService.start(options);
        system.createDispatcher("multi-dispatcher",
            java.util.concurrent.Executors.newWorkStealingPool(2));

        AtomicInteger messageCount1 = new AtomicInteger(0);
        AtomicInteger messageCount2 = new AtomicInteger(0);

        ActorRef actor1 = system.createRootActor("multi-dispatcher", new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("actor-1");
            }

            @Override
            public Actor createActor() {
                return new AbstractActor() {
                    @Override
                    public boolean process(ActorMsg msg) {
                        return onMessage(ActorMessage.<Object>builder()
                            .body(msg)
                            .build());
                    }

                    @Override
                    public <T> boolean onMessage(ActorMessage<T> message) {
                        messageCount1.incrementAndGet();
                        ActorId actor2Id = new StringActorId("actor-2");
                        system.tell(actor2Id, ActorMessage.<String>builder()
                            .body("forwarded:" + message.getBody())
                            .build());
                        return true;
                    }
                };
            }
        });

        ActorRef actor2 = system.createRootActor("multi-dispatcher", new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("actor-2");
            }

            @Override
            public Actor createActor() {
                return new AbstractActor() {
                    @Override
                    public boolean process(ActorMsg msg) {
                        return onMessage(ActorMessage.<Object>builder()
                            .body(msg)
                            .build());
                    }

                    @Override
                    public <T> boolean onMessage(ActorMessage<T> message) {
                        messageCount2.incrementAndGet();
                        return true;
                    }
                };
            }
        });

        Thread.sleep(50);

        actor1.tell(ActorMessage.<String>builder()
            .body("hello")
            .build());

        Thread.sleep(100);

        assertEquals(1, messageCount1.get(), "Actor 1 should receive one message");
        assertEquals(1, messageCount2.get(), "Actor 2 should receive forwarded message");
    }

    @Test
    void timerIntegration() throws InterruptedException {
        actorService.start(options);
        system.createDispatcher("timer-dispatcher",
            java.util.concurrent.Executors.newSingleThreadExecutor());

        CountDownLatch timerLatch = new CountDownLatch(1);
        AtomicBoolean timerFired = new AtomicBoolean(false);

        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("timer-actor");
            }

            @Override
            public Actor createActor() {
                return new AbstractActor() {
                    @Override
                    public boolean process(ActorMsg msg) {
                        return onMessage(ActorMessage.<Object>builder()
                            .body(msg)
                            .build());
                    }

                    @Override
                    public void start(ActorContext context) throws ActorException {
                        super.start(context);
                        context.getScheduler().schedule(
                            () -> context.getActorRef().tell(
                                ActorMessage.<Void>builder()
                                    .body(null)
                                    .deliveryOptions(new DeliveryOptions(-1, 0, "test-timer"))
                                    .build()
                            ),
                            50,
                            TimeUnit.MILLISECONDS
                        );
                    }

                    @Override
                    public void onTimer(String timerId) {
                        if ("test-timer".equals(timerId)) {
                            timerFired.set(true);
                            timerLatch.countDown();
                        }
                    }
                };
            }
        };

        system.createRootActor("timer-dispatcher", creator);

        assertTrue(timerLatch.await(1, TimeUnit.SECONDS), "Timer should fire within 1 second");
        assertTrue(timerFired.get(), "Timer should have fired");
    }

    @Test
    void priorityMessageDelivery() throws InterruptedException {
        actorService.start(options);
        system.createDispatcher("priority-dispatcher",
            java.util.concurrent.Executors.newSingleThreadExecutor());

        AtomicBoolean highPriorityProcessed = new AtomicBoolean(false);
        AtomicBoolean normalPriorityProcessed = new AtomicBoolean(false);

        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("priority-actor");
            }

            @Override
            public Actor createActor() {
                return new AbstractActor() {
                    @Override
                    public boolean process(ActorMsg msg) {
                        return onMessage(ActorMessage.<Object>builder()
                            .body(msg)
                            .build());
                    }

                    @Override
                    public <T> boolean onMessage(ActorMessage<T> message) {
                        String body = (String) message.getBody();
                        if (body.startsWith("high-")) {
                            highPriorityProcessed.set(true);
                        } else {
                            normalPriorityProcessed.set(true);
                        }
                        return true;
                    }
                };
            }
        };

        ActorRef actorRef = system.createRootActor("priority-dispatcher", creator);
        Thread.sleep(50);

        actorRef.tellWithHighPriority(ActorMessage.<String>builder().body("high-message").build());
        Thread.sleep(50);

        assertTrue(highPriorityProcessed.get(), "High priority message should be processed");
        assertFalse(normalPriorityProcessed.get(), "Normal priority should not be processed yet");

        actorRef.tell(ActorMessage.<String>builder().body("normal-message").build());
        Thread.sleep(50);

        assertTrue(normalPriorityProcessed.get(), "Normal priority message should be processed");
    }
}
