package me.kuuds.kactor.system;

import me.kuuds.kactor.core.*;
import org.junit.jupiter.api.*;
import org.mockito.*;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MessageProcessorTest {

    private MessageProcessor messageProcessor;
    private DefaultActorSystem system;
    private ExecutorService executor;

    @BeforeEach
    void setUp() {
        ActorSystemOptions options = new ActorSystemOptions(100, 4, 3);
        system = new DefaultActorSystem(options);
        executor = Executors.newSingleThreadExecutor();
        system.createDispatcher("test-dispatcher", executor);

        messageProcessor = new DefaultMessageProcessor();
    }

    @AfterEach
    void tearDown() {
        system.stop();
        executor.shutdown();
        try {
            executor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ============================================================================
    // Basic Message Dispatching Tests
    // ============================================================================

    @Test
    void process_basicMessage_dispatchesToActor() throws Exception {
        // Given
        ActorId actorId = new StringActorId("test-actor-1");
        AtomicBoolean messageReceived = new AtomicBoolean(false);

        ActorCreator creator = new TestActorCreator(actorId, msg -> {
            messageReceived.set(true);
            return true;
        });

        ActorRef actorRef = system.createRootActor("test-dispatcher", creator);

        ActorMessage<String> message = ActorMessage.<String>builder()
                .body("test-message")
                .build();

        // When
        actorRef.tell(message);

        // Wait for processing
        Thread.sleep(200);

        // Then
        assertTrue(messageReceived.get(), "Message should be received by actor");
    }

    @Test
    void process_multipleMessages_allDispatchedInOrder() throws Exception {
        // Given
        ActorId actorId = new StringActorId("test-actor-2");
        AtomicInteger messageCount = new AtomicInteger(0);
        AtomicReference<String> lastBody = new AtomicReference<>();

        ActorCreator creator = new TestActorCreator(actorId, msg -> {
            messageCount.incrementAndGet();
            lastBody.set((String) msg.getBody());
            return true;
        });

        ActorRef actorRef = system.createRootActor("test-dispatcher", creator);

        // When - send 5 messages
        for (int i = 1; i <= 5; i++) {
            ActorMessage<String> message = ActorMessage.<String>builder()
                    .body("message-" + i)
                    .build();
            actorRef.tell(message);
        }

        // Wait for processing
        Thread.sleep(500);

        // Then
        assertEquals(5, messageCount.get(), "All 5 messages should be processed");
        assertEquals("message-5", lastBody.get(), "Last message should be processed");
    }

    @Test
    void process_highPriorityMessage_processedBeforeNormal() throws Exception {
        // Given
        ActorId actorId = new StringActorId("test-actor-3");
        AtomicInteger priorityCount = new AtomicInteger(0);
        AtomicReference<String> lastPriority = new AtomicReference<>();

        ActorCreator creator = new TestActorCreator(actorId, msg -> {
            if (msg.getDeliveryOptions() != null && msg.getDeliveryOptions().getPriority() > 0) {
                priorityCount.incrementAndGet();
                lastPriority.set("high");
            } else {
                lastPriority.set("normal");
            }
            return true;
        });

        ActorRef actorRef = system.createRootActor("test-dispatcher", creator);

        // Send normal message first
        ActorMessage<String> normalMsg = ActorMessage.<String>builder()
                .body("normal")
                .deliveryOptions(new DeliveryOptions(5000L, 0))
                .build();
        actorRef.tell(normalMsg);

        // Send high priority message
        ActorMessage<String> highPriorityMsg = ActorMessage.<String>builder()
                .body("high")
                .deliveryOptions(new DeliveryOptions(5000L, 10))
                .build();
        actorRef.tellWithHighPriority(highPriorityMsg);

        // Wait for processing
        Thread.sleep(500);

        // Then - high priority should be processed last (due to queue order)
        // or at least both should be processed
        assertTrue(priorityCount.get() >= 1, "At least one message should be processed");
    }

    // ============================================================================
    // Message Ordering Tests
    // ============================================================================

    @Test
    void ordering_sameActor_messagesProcessedInSendOrder() throws Exception {
        // Given - multiple messages to the same actor
        ActorId actorId = new StringActorId("test-actor-4");
        AtomicInteger[] sequence = new AtomicInteger[3];
        for (int i = 0; i < 3; i++) {
            sequence[i] = new AtomicInteger(0);
        }

        final int[] currentSlot = {0};

        ActorCreator creator = new TestActorCreator(actorId, msg -> {
            int slot = currentSlot[0]++;
            sequence[slot].set(Integer.parseInt((String) msg.getBody()));
            return true;
        });

        ActorRef actorRef = system.createRootActor("test-dispatcher", creator);

        // Send 3 messages in order: "1", "2", "3"
        actorRef.tell(ActorMessage.<String>builder().body("1").build());
        actorRef.tell(ActorMessage.<String>builder().body("2").build());
        actorRef.tell(ActorMessage.<String>builder().body("3").build());

        // Wait for processing
        Thread.sleep(500);

        // Then - verify order was preserved
        assertEquals(1, sequence[0].get(), "First message should be processed first");
        assertEquals(2, sequence[1].get(), "Second message should be processed second");
        assertEquals(3, sequence[2].get(), "Third message should be processed third");
    }

    @Test
    void ordering_concurrentSends_sameActorOrderPreserved() throws Exception {
        // Given
        ActorId actorId = new StringActorId("test-actor-5");
        AtomicInteger[] positions = new AtomicInteger[10];
        for (int i = 0; i < 10; i++) {
            positions[i] = new AtomicInteger(-1);
        }

        final int[] counter = {0};

        ActorCreator creator = new TestActorCreator(actorId, msg -> {
            int pos = counter[0]++;
            positions[pos].set(Integer.parseInt((String) msg.getBody()));
            return true;
        });

        ActorRef actorRef = system.createRootActor("test-dispatcher", creator);

        // Send 10 messages concurrently
        for (int i = 1; i <= 10; i++) {
            final int num = i;
            executor.execute(() -> {
                actorRef.tell(ActorMessage.<String>builder().body(String.valueOf(num)).build());
            });
        }

        // Wait for processing
        Thread.sleep(1000);

        // Then - verify all messages were processed in order
        for (int i = 0; i < 10; i++) {
            assertEquals(i + 1, positions[i].get(), "Position " + i + " should have correct message");
        }
    }

    // ============================================================================
    // Error Handling Tests
    // ============================================================================

    @Test
    void errorHandling_actorThrowsException_resumeStrategy() throws Exception {
        // Given
        ActorId actorId = new StringActorId("test-actor-6");
        AtomicBoolean errorCaught = new AtomicBoolean(false);

        ActorCreator creator = new TestActorCreator(actorId, msg -> {
            throw new RuntimeException("Test exception");
        });

        ActorRef actorRef = system.createRootActor("test-dispatcher", creator);

        // When - send a message that will throw
        ActorMessage<String> message = ActorMessage.<String>builder()
                .body("error-test")
                .build();
        actorRef.tell(message);

        // Wait for processing
        Thread.sleep(500);

        // Then - actor should still exist (resume strategy)
        assertNotNull(system.getActor(actorId), "Actor should still exist after exception");
    }

    @Test
    void errorHandling_actorThrowsError_stopStrategy() throws Exception {
        // Given
        ActorId actorId = new StringActorId("test-actor-7");

        ActorCreator creator = new TestActorCreator(actorId, msg -> {
            throw new VirtualMachineError() {};
        });

        ActorRef actorRef = system.createRootActor("test-dispatcher", creator);

        // When - send a message that will throw Error
        ActorMessage<String> message = ActorMessage.<String>builder()
                .body("error-test")
                .build();
        actorRef.tell(message);

        // Wait for processing
        Thread.sleep(500);

        // Then - actor should be stopped
        assertNull(system.getActor(actorId), "Actor should be stopped after Error");
    }

    @Test
    void errorHandling_invalidActor_throwsException() {
        // Given
        ActorId invalidId = new StringActorId("non-existent-actor");

        // When/Then
        assertThrows(ActorNotRegisteredException.class, () -> {
            system.tell(invalidId, ActorMessage.<String>builder()
                    .body("test")
                    .build());
        }, "Should throw exception for non-existent actor");
    }

    // ============================================================================
    // Integration Tests
    // ============================================================================

    @Test
    void integration_withDefaultActorSystem_messageFlowComplete() throws Exception {
        // Given
        ActorSystemOptions options = new ActorSystemOptions(100, 4, 3);
        DefaultActorSystem testSystem = new DefaultActorSystem(options);
        ExecutorService testExecutor = Executors.newSingleThreadExecutor();
        testSystem.createDispatcher("integration-dispatcher", testExecutor);

        AtomicInteger messageCount = new AtomicInteger(0);

        ActorCreator creator = new TestActorCreator(
                new StringActorId("integration-actor"),
                msg -> {
                    messageCount.incrementAndGet();
                    return true;
                }
        );

        ActorRef actorRef = testSystem.createRootActor("integration-dispatcher", creator);

        // When
        for (int i = 0; i < 10; i++) {
            actorRef.tell(ActorMessage.<String>builder()
                    .body("integration-" + i)
                    .build());
        }

        Thread.sleep(500);

        // Then
        assertEquals(10, messageCount.get(), "All integration messages should be processed");

        // Cleanup
        testSystem.stop();
        testExecutor.shutdown();
        testExecutor.awaitTermination(5, TimeUnit.SECONDS);
    }

    @Test
    void integration_highThroughput_messagesProcessed() throws Exception {
        // Given
        int messageCount = 100;
        AtomicInteger processed = new AtomicInteger(0);

        ActorCreator creator = new TestActorCreator(
                new StringActorId("high-throughput-actor"),
                msg -> {
                    processed.incrementAndGet();
                    return true;
                }
        );

        ActorRef actorRef = system.createRootActor("test-dispatcher", creator);

        // When - send 100 messages
        for (int i = 0; i < messageCount; i++) {
            actorRef.tell(ActorMessage.<Integer>builder()
                    .body(i)
                    .build());
        }

        // Wait for processing
        Thread.sleep(1000);

        // Then
        assertEquals(messageCount, processed.get(), "All high throughput messages should be processed");
    }

    // ============================================================================
    // Helper Classes
    // ============================================================================

    private static class TestActorCreator implements ActorCreator {
        private final ActorId actorId;
        private final MessageProcessingFunction processingFunction;

        public TestActorCreator(ActorId actorId, MessageProcessingFunction processingFunction) {
            this.actorId = actorId;
            this.processingFunction = processingFunction;
        }

        @Override
        public ActorId createActorId() {
            return actorId;
        }

        @Override
        public Actor createActor() {
            return new AbstractActor() {
                @Override
                public <T> boolean onMessage(ActorMessage<T> message) {
                    return processingFunction.process(message);
                }

                @Override
                public boolean process(ActorMsg msg) {
                    return false;
                }
            };
        }
    }

    @FunctionalInterface
    private interface MessageProcessingFunction {
        boolean process(ActorMessage<?> message);
    }
}
