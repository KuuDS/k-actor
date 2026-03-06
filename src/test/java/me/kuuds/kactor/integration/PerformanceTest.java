package me.kuuds.kactor.integration;

import me.kuuds.kactor.core.*;
import me.kuuds.kactor.system.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Performance and concurrency tests for the K-Actor framework.
 */
class PerformanceTest {

    private ActorSystemOptions options;
    private DefaultActorSystem system;
    private ActorService actorService;

    @BeforeEach
    void setUp() {
        options = new ActorSystemOptions(100, 8, 3);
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
    void messageThroughput() throws InterruptedException {
        actorService.start(options);
        system.createDispatcher("perf-dispatcher",
            Executors.newFixedThreadPool(4));

        AtomicInteger messageCount = new AtomicInteger(0);
        CountDownLatch completionLatch = new CountDownLatch(1000);

        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("throughput-actor");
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
                        messageCount.incrementAndGet();
                        completionLatch.countDown();
                        return true;
                    }
                };
            }
        };

        ActorRef actorRef = system.createRootActor("perf-dispatcher", creator);
        Thread.sleep(50);

        long startTime = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            actorRef.tell(ActorMessage.<String>builder()
                .body("message-" + i)
                .build());
        }
        long endTime = System.nanoTime();

        assertTrue(completionLatch.await(5, TimeUnit.SECONDS), 
            "All messages should be processed within 5 seconds");
        assertEquals(1000, messageCount.get(), "Should process all 1000 messages");

        long durationMs = (endTime - startTime) / 1_000_000;
        assertTrue(durationMs > 0, "Duration should be positive for throughput calculation");
        System.out.println("Processed 1000 messages in " + durationMs + "ms");
        System.out.println("Throughput: " + (1000 * 1000 / durationMs) + " msg/sec");
    }

    @Test
    void messageLatency() throws InterruptedException {
        actorService.start(options);
        system.createDispatcher("latency-dispatcher",
            Executors.newFixedThreadPool(2));

        AtomicLong totalLatency = new AtomicLong(0);
        AtomicInteger messageCount = new AtomicInteger(0);
        CountDownLatch completionLatch = new CountDownLatch(100);

        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("latency-actor");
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
                        String sendTimeStr = message.getHeaders() != null 
                            ? message.getHeaders().get("sendTime") 
                            : null;
                        if (sendTimeStr != null) {
                            long sendTime = Long.parseLong(sendTimeStr);
                            long latency = System.nanoTime() - sendTime;
                            totalLatency.addAndGet(latency);
                            messageCount.incrementAndGet();
                        }
                        completionLatch.countDown();
                        return true;
                    }
                };
            }
        };

        ActorRef actorRef = system.createRootActor("latency-dispatcher", creator);
        Thread.sleep(50);

        for (int i = 0; i < 100; i++) {
            java.util.Map<String, String> headers = new java.util.HashMap<>();
            headers.put("sendTime", String.valueOf(System.nanoTime()));
            
            actorRef.tell(ActorMessage.<String>builder()
                .body("message-" + i)
                .headers(headers)
                .build());
            Thread.sleep(10);
        }

        assertTrue(completionLatch.await(10, TimeUnit.SECONDS),
            "All messages should be processed within 10 seconds");
        assertEquals(100, messageCount.get(), "Should process all 100 messages");

        double avgLatencyMicros = (totalLatency.get() / 100.0) / 1_000.0;
        System.out.println("Average message latency: " + avgLatencyMicros + " microseconds");
        assertTrue(avgLatencyMicros < 10000, 
            "Average latency should be less than 10ms");
    }

    @Test
    void multipleActorsUnderLoad() throws InterruptedException {
        actorService.start(options);
        system.createDispatcher("load-dispatcher",
            Executors.newWorkStealingPool(8));

        int numActors = 10;
        int messagesPerActor = 100;
        AtomicInteger totalProcessed = new AtomicInteger(0);
        CountDownLatch completionLatch = new CountDownLatch(numActors * messagesPerActor);

        for (int i = 0; i < numActors; i++) {
            final int actorIndex = i;
            ActorCreator creator = new ActorCreator() {
                @Override
                public ActorId createActorId() {
                    return new StringActorId("load-actor-" + actorIndex);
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
                            totalProcessed.incrementAndGet();
                            completionLatch.countDown();
                            return true;
                        }
                    };
                }
            };

            system.createRootActor("load-dispatcher", creator);
        }

        Thread.sleep(100);

        ActorRef firstActor = system.getActor(new StringActorId("load-actor-0"));
        assertNotNull(firstActor, "First actor should be created");

        for (int i = 0; i < numActors; i++) {
            ActorRef actorRef = system.getActor(new StringActorId("load-actor-" + i));
            for (int j = 0; j < messagesPerActor; j++) {
                actorRef.tell(ActorMessage.<String>builder()
                    .body("actor-" + i + "-message-" + j)
                    .build());
            }
        }

        assertTrue(completionLatch.await(10, TimeUnit.SECONDS),
            "All messages should be processed within 10 seconds");
        assertEquals(numActors * messagesPerActor, totalProcessed.get(),
            "Should process all messages from all actors");
        System.out.println("Processed " + totalProcessed.get() + " messages across " + numActors + " actors");
    }

    @Test
    void highMessageVolume() throws InterruptedException {
        actorService.start(options);
        system.createDispatcher("volume-dispatcher",
            Executors.newFixedThreadPool(4));

        AtomicInteger processedCount = new AtomicInteger(0);
        int messageCount = 5000;
        CountDownLatch completionLatch = new CountDownLatch(messageCount);

        ActorCreator creator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("volume-actor");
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
                        processedCount.incrementAndGet();
                        completionLatch.countDown();
                        return true;
                    }
                };
            }
        };

        ActorRef actorRef = system.createRootActor("volume-dispatcher", creator);
        Thread.sleep(50);

        long startTime = System.nanoTime();
        for (int i = 0; i < messageCount; i++) {
            actorRef.tell(ActorMessage.<String>builder()
                .body("message-" + i)
                .build());
        }
        long endTime = System.nanoTime();

        assertTrue(completionLatch.await(15, TimeUnit.SECONDS),
            "All messages should be processed within 15 seconds");
        assertEquals(messageCount, processedCount.get(),
            "Should process all " + messageCount + " messages");

        long durationMs = (endTime - startTime) / 1_000_000;
        System.out.println("Processed " + messageCount + " messages in " + durationMs + "ms");
        System.out.println("Throughput: " + (messageCount * 1000 / durationMs) + " msg/sec");
    }

    @Test
    void concurrentTimerScheduling() throws InterruptedException {
        actorService.start(options);
        system.createDispatcher("timer-dispatcher",
            Executors.newFixedThreadPool(4));

        int numTimers = 50;
        AtomicInteger timerCount = new AtomicInteger(0);
        CountDownLatch timerLatch = new CountDownLatch(numTimers);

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
                        for (int i = 0; i < numTimers; i++) {
                            final int timerId = i;
                            context.getScheduler().schedule(
                                () -> context.getActorRef().tell(
                                    ActorMessage.<Void>builder()
                                        .body(null)
                                        .deliveryOptions(new DeliveryOptions(-1, 0, "timer-" + timerId))
                                        .build()
                                ),
                                10 + (i * 2),
                                TimeUnit.MILLISECONDS
                            );
                        }
                    }

                    @Override
                    public void onTimer(String timerId) {
                        timerCount.incrementAndGet();
                        timerLatch.countDown();
                    }
                };
            }
        };

        system.createRootActor("timer-dispatcher", creator);

        assertTrue(timerLatch.await(5, TimeUnit.SECONDS),
            "All timers should fire within 5 seconds");
        assertEquals(numTimers, timerCount.get(),
            "All " + numTimers + " timers should fire");
        System.out.println("All " + numTimers + " timers fired successfully");
    }
}
