package me.kuuds.kactor.system;

import me.kuuds.kactor.core.*;
import org.junit.jupiter.api.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class RootActorTest {

    private ActorService actorService;
    private ActorSystemContext actorContext;
    private ExecutorService testDispatcher;
    private ScheduledExecutorService testScheduler;

    @BeforeEach
    void setUp() {
        actorContext = new ActorSystemContext();
        actorService = new DefaultActorService(actorContext);
        testDispatcher = Executors.newSingleThreadExecutor();
        testScheduler = Executors.newScheduledThreadPool(2);
    }

    @AfterEach
    void tearDown() {
        if (actorService != null && actorService.getSystem() != null) {
            actorService.stop();
        }
        if (testDispatcher != null) {
            testDispatcher.shutdownNow();
        }
        if (testScheduler != null) {
            testScheduler.shutdownNow();
        }
    }

    @Test
    void start_initializesActorSystemWithRootActor() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        assertNotNull(actorService.getSystem());
        ActorRef appActor = actorService.getActor(new StringActorId(RootActorCreator.APP_ACTOR_ID));
        assertNotNull(appActor);
    }

    @Test
    void rootActorCreatedWithCorrectId() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        ActorRef appActor = actorService.getActor(new StringActorId(RootActorCreator.APP_ACTOR_ID));
        assertNotNull(appActor);
        assertEquals(RootActorCreator.APP_ACTOR_ID, appActor.getActorId().getId());
    }

    @Test
    void rootActorLifecycle_startCalledOnInitialization() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        AtomicBoolean startCalled = new AtomicBoolean(false);
        
        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("custom-root");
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
                        startCalled.set(true);
                        return true;
                    }

                    @Override
                    public void start(ActorContext context) throws ActorException {
                        startCalled.set(true);
                    }
                };
            }
        };

        ActorRef actorRef = actorService.createRootActor("app-dispatcher", creator);
        
        assertTrue(startCalled.get(), "start() should be called during actor initialization");
    }

    @Test
    void rootActorLifecycle_stopCalledOnShutdown() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        AtomicBoolean stopCalled = new AtomicBoolean(false);
        
        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("lifecycle-stop-test");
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

                    @Override
                    public void stop() throws ActorException {
                        stopCalled.set(true);
                    }
                };
            }
        };

        ActorRef actorRef = actorService.createRootActor("app-dispatcher", creator);
        actorService.stop(actorRef);
        
        assertTrue(stopCalled.get(), "stop() should be called when actor is stopped");
    }

    @Test
    void rootActorHandlesAppInitMsg() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        AtomicBoolean appInitReceived = new AtomicBoolean(false);
        AtomicInteger messageCounter = new AtomicInteger(0);
        
        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("app-init-test");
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
                        messageCounter.incrementAndGet();
                        if (message.getBody() instanceof AppInitMsg) {
                            appInitReceived.set(true);
                        }
                        return true;
                    }
                };
            }
        };

        ActorRef actorRef = actorService.createRootActor("app-dispatcher", creator);
        
        actorRef.tell(new AppInitMsg());
        
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            fail("Interrupted while waiting for message processing");
        }
        
        assertTrue(appInitReceived.get(), "Actor should receive AppInitMsg");
    }

    @Test
    void rootActorProcessesActorMessageWithBody() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        AtomicReference<String> receivedBody = new AtomicReference<>(null);
        
        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("message-body-test");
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
                        receivedBody.set(message.getBody().toString());
                        return true;
                    }
                };
            }
        };

        ActorRef actorRef = actorService.createRootActor("app-dispatcher", creator);
        
        ActorMessage<String> message = ActorMessage.<String>builder()
                .body("test-message-body")
                .build();
        
        actorRef.tell(message);
        
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            fail("Interrupted while waiting for message processing");
        }
        
        assertEquals("test-message-body", receivedBody.get());
    }

    @Test
    void rootActorCanTellSelfWithActorMessage() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        AtomicBoolean messageProcessed = new AtomicBoolean(false);
        
        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("self.tell-test");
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
                        messageProcessed.set(true);
                        return true;
                    }

                    @Override
                    public void start(ActorContext context) throws ActorException {
                        context.getActorRef().tell(
                            ActorMessage.<String>builder()
                                .body("self-message")
                                .build()
                        );
                    }
                };
            }
        };

        ActorRef actorRef = actorService.createRootActor("app-dispatcher", creator);
        
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            fail("Interrupted while waiting for self-message processing");
        }
        
        assertTrue(messageProcessed.get(), "Self-told message should be processed");
    }

    @Test
    void rootActorWithTimer_schedulesAndReceivesTimer() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        AtomicBoolean timerFired = new AtomicBoolean(false);
        AtomicInteger timerCount = new AtomicInteger(0);
        
        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("timer-test");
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

                    @Override
                    public void onTimer(String timerId) {
                        if ("test-timer".equals(timerId)) {
                            timerFired.set(true);
                            timerCount.incrementAndGet();
                        }
                    }

                    @Override
                    public void start(ActorContext context) throws ActorException {
                        context.getScheduler().schedule(
                            () -> context.getActorRef().tell(
                                ActorMessage.<Void>builder()
                                    .body(null)
                                    .deliveryOptions(new DeliveryOptions(-1, 0, "test-timer"))
                                    .build()
                            ),
                            100,
                            TimeUnit.MILLISECONDS
                        );
                    }
                };
            }
        };

        ActorRef actorRef = actorService.createRootActor("app-dispatcher", creator);
        
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            fail("Interrupted while waiting for timer");
        }
        
        assertTrue(timerFired.get() || timerCount.get() > 0, "Timer should have fired");
    }

    @Test
    void rootActorIntegrationWithActorService() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        ActorRef rootActor = actorService.getActor(new StringActorId(RootActorCreator.APP_ACTOR_ID));
        assertNotNull(rootActor, "Root actor should be registered with ActorService");
        
        AtomicBoolean received = new AtomicBoolean(false);
        
        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("integration-test");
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
                        received.set(true);
                        return true;
                    }
                };
            }
        };

        ActorRef testActor = actorService.createRootActor("app-dispatcher", creator);
        
        testActor.tell(
            ActorMessage.<String>builder()
                .body("integration-test-message")
                .build()
        );
        
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            fail("Interrupted while waiting for message");
        }
        
        assertTrue(received.get(), "ActorService should be able to route messages to actors");
    }

    @Test
    void rootActorHandlesMultipleMessageTypes() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        AtomicInteger stringMessages = new AtomicInteger(0);
        AtomicInteger intMessages = new AtomicInteger(0);
        AtomicInteger customMessages = new AtomicInteger(0);
        
        class CustomMessage {
            final String data;
            CustomMessage(String data) { this.data = data; }
        }
        
        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("multi-type-test");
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
                        if (message.getBody() instanceof String) {
                            stringMessages.incrementAndGet();
                        } else if (message.getBody() instanceof Integer) {
                            intMessages.incrementAndGet();
                        } else if (message.getBody() instanceof CustomMessage) {
                            customMessages.incrementAndGet();
                        }
                        return true;
                    }
                };
            }
        };

        ActorRef actorRef = actorService.createRootActor("app-dispatcher", creator);
        
        actorRef.tell(ActorMessage.<String>builder().body("test").build());
        actorRef.tell(ActorMessage.<Integer>builder().body(42).build());
        actorRef.tell(ActorMessage.<CustomMessage>builder()
            .body(new CustomMessage("custom"))
            .build());
        
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            fail("Interrupted while waiting for messages");
        }
        
        assertEquals(1, stringMessages.get(), "Should receive 1 string message");
        assertEquals(1, intMessages.get(), "Should receive 1 integer message");
        assertEquals(1, customMessages.get(), "Should receive 1 custom message");
    }

    @Test
    void rootActorMessageHeadersAndDeliveryOptionsPreserved() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        AtomicReference<Map<String, String>> receivedHeaders = new AtomicReference<>(null);
        AtomicReference<DeliveryOptions> receivedOptions = new AtomicReference<>(null);
        
        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("headers-test");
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
                        receivedHeaders.set(message.getHeaders());
                        receivedOptions.set(message.getDeliveryOptions());
                        return true;
                    }
                };
            }
        };

        ActorRef actorRef = actorService.createRootActor("app-dispatcher", creator);
        
        Map<String, String> headers = new HashMap<>();
        headers.put("header1", "value1");
        headers.put("header2", "value2");
        DeliveryOptions optionsObj = new DeliveryOptions(5000L, 10);
        
        actorRef.tell(
            ActorMessage.<String>builder()
                .body("test")
                .headers(headers)
                .deliveryOptions(optionsObj)
                .build()
        );
        
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            fail("Interrupted while waiting for message");
        }
        
        assertNotNull(receivedHeaders.get(), "Headers should be preserved");
        assertEquals(2, receivedHeaders.get().size(), "Should have 2 headers");
        assertEquals("value1", receivedHeaders.get().get("header1"));
        assertEquals(optionsObj, receivedOptions.get(), "DeliveryOptions should be preserved");
    }

    @Test
    void rootActorNullBodyMessageSupported() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        AtomicBoolean received = new AtomicBoolean(false);
        AtomicReference<String> msgType = new AtomicReference<>(null);
        
        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("null-body-test");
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
                        received.set(true);
                        msgType.set(message.getMsgType());
                        return true;
                    }
                };
            }
        };

        ActorRef actorRef = actorService.createRootActor("app-dispatcher", creator);
        
        actorRef.tell(
            ActorMessage.<Void>builder()
                .body(null)
                .build()
        );
        
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            fail("Interrupted while waiting for message");
        }
        
        assertTrue(received.get(), "Actor should handle null body messages");
        assertNotNull(msgType.get(), "Message type should be set");
    }

    @Test
    void rootActorRecipientFieldPreserved() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        AtomicReference<ActorId> receivedRecipient = new AtomicReference<>(null);
        
        ActorId recipient = new StringActorId("test-recipient");
        
        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("recipient-test");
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
                        receivedRecipient.set(message.getRecipient());
                        return true;
                    }
                };
            }
        };

        ActorRef actorRef = actorService.createRootActor("app-dispatcher", creator);
        
        actorRef.tell(
            ActorMessage.<String>builder()
                .body("test")
                .recipient(recipient)
                .build()
        );
        
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            fail("Interrupted while waiting for message");
        }
        
        assertEquals(recipient, receivedRecipient.get(), "Recipient should be preserved");
    }

    @Test
    void rootActorMultipleActorsInSystem() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        AtomicInteger counter1 = new AtomicInteger(0);
        AtomicInteger counter2 = new AtomicInteger(0);
        
        ActorCreator creator1 = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("multi-actor-1");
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
                        counter1.incrementAndGet();
                        return true;
                    }
                };
            }
        };
        
        ActorCreator creator2 = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("multi-actor-2");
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
                        counter2.incrementAndGet();
                        return true;
                    }
                };
            }
        };

        ActorRef actor1 = actorService.createRootActor("app-dispatcher", creator1);
        ActorRef actor2 = actorService.createRootActor("app-dispatcher", creator2);
        
        actor1.tell(ActorMessage.<Void>builder().body(null).build());
        actor2.tell(ActorMessage.<Void>builder().body(null).build());
        
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            fail("Interrupted while waiting for messages");
        }
        
        assertEquals(1, counter1.get(), "Actor 1 should receive 1 message");
        assertEquals(1, counter2.get(), "Actor 2 should receive 1 message");
    }

    @Test
    void appInitMsgHasCorrectMessageType() {
        AppInitMsg msg = new AppInitMsg();
        assertEquals("AppInitMsg", msg.getMsgType());
    }

    @Test
    void rootActorHandlesAppInitMsgDuringSystemInit() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        ActorRef rootActor = actorService.getActor(new StringActorId(RootActorCreator.APP_ACTOR_ID));
        assertNotNull(rootActor, "RootActor should exist after system start");
        
        AtomicBoolean received = new AtomicBoolean(false);
        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("init-check");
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
                        if (message.getBody() instanceof AppInitMsg) {
                            received.set(true);
                        }
                        return true;
                    }
                };
            }
        };
        
        ActorRef testActor = actorService.createRootActor("app-dispatcher", creator);
        
        // Send AppInitMsg directly to the test actor (not root actor)
        testActor.tell(new AppInitMsg());
        
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            fail("Interrupted while waiting for AppInitMsg");
        }
        
        assertTrue(received.get(), "Test actor should receive AppInitMsg");
    }

    @Test
    void rootActorCanStopAndRestart() {
        ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);
        actorService.start(options);

        AtomicInteger startCount = new AtomicInteger(0);
        AtomicInteger stopCount = new AtomicInteger(0);
        AtomicInteger messageCount = new AtomicInteger(0);
        
        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("restart-test");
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
                        messageCount.incrementAndGet();
                        return true;
                    }

                    @Override
                    public void start(ActorContext context) throws ActorException {
                        startCount.incrementAndGet();
                    }

                    @Override
                    public void stop() throws ActorException {
                        stopCount.incrementAndGet();
                    }
                };
            }
        };

        ActorRef actorRef = actorService.createRootActor("app-dispatcher", creator);
        
        actorRef.tell(ActorMessage.<Void>builder().body(null).build());
        actorRef.tell(ActorMessage.<Void>builder().body(null).build());
        
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            fail("Interrupted");
        }
        
        int initialMessageCount = messageCount.get();
        assertEquals(2, initialMessageCount, "Should have processed 2 messages");
        
        actorService.stop(actorRef);
        
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            fail("Interrupted");
        }
        
        assertEquals(1, stopCount.get(), "stop() should be called once");
        
        assertEquals(1, stopCount.get(), "stop() should be called once");
        
        AtomicInteger restartStartCount = new AtomicInteger(0);
        AtomicInteger restartStopCount = new AtomicInteger(0);
        
        ActorCreator restartCreator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("restart-test");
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

                    @Override
                    public void start(ActorContext context) throws ActorException {
                        restartStartCount.incrementAndGet();
                    }

                    @Override
                    public void stop() throws ActorException {
                        restartStopCount.incrementAndGet();
                    }
                };
            }
        };
        
        actorRef = actorService.createRootActor("app-dispatcher", restartCreator);
        
        actorRef.tell(ActorMessage.<Void>builder().body(null).build());
        
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            fail("Interrupted");
        }
        
        assertEquals(1, restartStartCount.get(), "start() should be called for the new actor instance");
    }
}
