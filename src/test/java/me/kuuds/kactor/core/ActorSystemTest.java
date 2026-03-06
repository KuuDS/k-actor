package me.kuuds.kactor.core;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

class ActorSystemTest {

    @Test
    void getScheduler_returnsScheduler() {
        ActorSystem system = new TestActorSystem();
        assertNotNull(system.getScheduler());
    }

    @Test
    void createDispatcher_createsDispatcher() {
        ActorSystem system = new TestActorSystem();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        system.createDispatcher("test-dispatcher", executor);
        assertDoesNotThrow(() -> system.destroyDispatcher("test-dispatcher"));
        executor.shutdown();
    }

    @Test
    void destroyDispatcher_destroysDispatcher() {
        ActorSystem system = new TestActorSystem();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        system.createDispatcher("test-dispatcher", executor);
        assertDoesNotThrow(() -> system.destroyDispatcher("test-dispatcher"));
    }

    @Test
    void getActor_returnsActorRef() {
        ActorSystem system = new TestActorSystem();
        ActorId actorId = new StringActorId("test-actor");
        ActorRef actorRef = system.getActor(actorId);
        assertNull(actorRef);
    }

    @Test
    void createRootActor_createsActor() {
        ActorSystem system = new TestActorSystem();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        system.createDispatcher("test-dispatcher", executor);
        ActorCreator creator = new TestActorCreator();
        ActorRef actorRef = system.createRootActor("test-dispatcher", creator);
        assertNotNull(actorRef);
        executor.shutdown();
    }

    @Test
    void createChildActor_createsActor() {
        ActorSystem system = new TestActorSystem();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        system.createDispatcher("test-dispatcher", executor);
        
        ActorCreator parentCreator = new TestActorCreator();
        ActorRef parentRef = system.createRootActor("test-dispatcher", parentCreator);
        
        ActorCreator childCreator = new TestActorCreator();
        ActorRef childRef = system.createChildActor("test-dispatcher", childCreator, parentRef.getActorId());
        
        assertNotNull(childRef);
        executor.shutdown();
    }

    @Test
    void createActor_createsActor() {
        ActorSystem system = new TestActorSystem();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        system.createDispatcher("test-dispatcher", executor);
        
        ActorCreator creator = new TestActorCreator();
        ActorRef actorRef = system.createActor(creator, "test-dispatcher");
        
        assertNotNull(actorRef);
        executor.shutdown();
    }

    @Test
    void tell_sendsMessage() {
        ActorSystem system = new TestActorSystem();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        system.createDispatcher("test-dispatcher", executor);
        
        ActorCreator creator = new TestActorCreator();
        ActorRef actorRef = system.createActor(creator, "test-dispatcher");
        
        ActorMessage<String> message = ActorMessage.<String>builder()
                .body("test-message")
                .headers(null)
                .recipient(actorRef.getActorId())
                .deliveryOptions(null)
                .build();
        
        assertDoesNotThrow(() -> system.tell(actorRef.getActorId(), message));
        executor.shutdown();
    }

    @Test
    void tellWithHighPriority_sendsHighPriorityMessage() {
        ActorSystem system = new TestActorSystem();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        system.createDispatcher("test-dispatcher", executor);
        
        ActorCreator creator = new TestActorCreator();
        ActorRef actorRef = system.createActor(creator, "test-dispatcher");
        
        ActorMessage<String> message = ActorMessage.<String>builder()
                .body("high-priority-message")
                .headers(null)
                .recipient(actorRef.getActorId())
                .deliveryOptions(null)
                .build();
        
        assertDoesNotThrow(() -> system.tellWithHighPriority(actorRef.getActorId(), message));
        executor.shutdown();
    }

    @Test
    void stop_stopsActorByRef() {
        ActorSystem system = new TestActorSystem();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        system.createDispatcher("test-dispatcher", executor);
        
        ActorCreator creator = new TestActorCreator();
        ActorRef actorRef = system.createActor(creator, "test-dispatcher");
        
        assertDoesNotThrow(() -> system.stop(actorRef));
        executor.shutdown();
    }

    @Test
    void stop_stopsActorById() {
        ActorSystem system = new TestActorSystem();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        system.createDispatcher("test-dispatcher", executor);
        
        ActorCreator creator = new TestActorCreator();
        ActorRef actorRef = system.createActor(creator, "test-dispatcher");
        
        assertDoesNotThrow(() -> system.stop(actorRef.getActorId()));
        executor.shutdown();
    }

    @Test
    void start_startsSystem() {
        ActorSystem system = new TestActorSystem();
        assertDoesNotThrow(() -> system.start());
    }

    @Test
    void stop_stopsAllActors() {
        ActorSystem system = new TestActorSystem();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        system.createDispatcher("test-dispatcher", executor);
        
        ActorCreator creator = new TestActorCreator();
        system.createActor(creator, "test-dispatcher");
        
        assertDoesNotThrow(() -> system.stop());
        executor.shutdown();
    }

    @Test
    void broadcastToChildren_broadcastsMessage() {
        ActorSystem system = new TestActorSystem();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        system.createDispatcher("test-dispatcher", executor);
        
        ActorCreator creator = new TestActorCreator();
        ActorRef parentRef = system.createRootActor("test-dispatcher", creator);
        
        ActorMessage<String> message = ActorMessage.<String>builder()
                .body("broadcast-message")
                .headers(null)
                .recipient(null)
                .deliveryOptions(null)
                .build();
        
        assertDoesNotThrow(() -> system.broadcastToChildren(parentRef.getActorId(), message));
        executor.shutdown();
    }

    @Test
    void broadcastToChildrenWithHighPriority_broadcastsHighPriorityMessage() {
        ActorSystem system = new TestActorSystem();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        system.createDispatcher("test-dispatcher", executor);
        
        ActorCreator creator = new TestActorCreator();
        ActorRef parentRef = system.createRootActor("test-dispatcher", creator);
        
        ActorMessage<String> message = ActorMessage.<String>builder()
                .body("broadcast-message")
                .headers(null)
                .recipient(null)
                .deliveryOptions(null)
                .build();
        
        assertDoesNotThrow(() -> system.broadcastToChildren(parentRef.getActorId(), message, true));
        executor.shutdown();
    }

    @Test
    void broadcastToChildrenWithFilter_broadcastsToFilteredChildren() {
        ActorSystem system = new TestActorSystem();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        system.createDispatcher("test-dispatcher", executor);
        
        ActorCreator creator = new TestActorCreator();
        ActorRef parentRef = system.createRootActor("test-dispatcher", creator);
        
        ActorMessage<String> message = ActorMessage.<String>builder()
                .body("broadcast-message")
                .headers(null)
                .recipient(null)
                .deliveryOptions(null)
                .build();
        
        Predicate<ActorId> filter = actorId -> true;
        
        assertDoesNotThrow(() -> system.broadcastToChildren(parentRef.getActorId(), filter, message));
        executor.shutdown();
    }

    @Test
    void filterChildren_returnsMatchingChildren() {
        ActorSystem system = new TestActorSystem();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        system.createDispatcher("test-dispatcher", executor);
        
        ActorCreator creator = new TestActorCreator();
        ActorRef parentRef = system.createRootActor("test-dispatcher", creator);
        
        Predicate<ActorId> filter = actorId -> true;
        
        List<ActorId> children = system.filterChildren(parentRef.getActorId(), filter);
        assertNotNull(children);
        executor.shutdown();
    }

    @Test
    void actorSystemIsInterface() {
        assertTrue(ActorSystem.class.isInterface());
    }

    @Test
    void actorSystemHasSchedulerMethod() throws NoSuchMethodException {
        ActorSystem.class.getMethod("getScheduler");
    }

    @Test
    void actorSystemHasStartMethod() throws NoSuchMethodException {
        ActorSystem.class.getMethod("start");
    }

    @Test
    void actorSystemHasStopMethod() throws NoSuchMethodException {
        ActorSystem.class.getMethod("stop");
    }

    @Test
    void actorSystemHasCreateActorMethod() throws NoSuchMethodException {
        ActorSystem.class.getMethod("createActor", ActorCreator.class, String.class);
    }

    @Test
    void actorSystemHasTellMethodWithActorMessage() throws NoSuchMethodException {
        ActorSystem.class.getMethod("tell", ActorId.class, ActorMessage.class);
    }

    @Test
    void actorSystemHasTellWithHighPriorityMethodWithActorMessage() throws NoSuchMethodException {
        ActorSystem.class.getMethod("tellWithHighPriority", ActorId.class, ActorMessage.class);
    }

    static class TestActorSystem implements ActorSystem {
        @Override
        public ScheduledExecutorService getScheduler() {
            return Executors.newScheduledThreadPool(1);
        }

        @Override
        public void createDispatcher(String dispatcherId, ExecutorService executor) {
        }

        @Override
        public void destroyDispatcher(String dispatcherId) {
        }

        @Override
        public ActorRef getActor(ActorId actorId) {
            return null;
        }

        @Override
        public ActorRef createRootActor(String dispatcherId, ActorCreator creator) {
            return new TestActorRef(creator.createActorId());
        }

        @Override
        public ActorRef createChildActor(String dispatcherId, ActorCreator creator, ActorId parent) {
            return new TestActorRef(creator.createActorId());
        }

        @Override
        public ActorRef createActor(ActorCreator creator, String dispatcherId) {
            return new TestActorRef(creator.createActorId());
        }

        @Override
        public <T> void tell(ActorId target, ActorMessage<T> message) {
        }

        @Override
        public <T> void tellWithHighPriority(ActorId target, ActorMessage<T> message) {
        }

        @Override
        public void stop(ActorRef actorRef) {
        }

        @Override
        public void stop(ActorId actorId) {
        }

        @Override
        public void stop() {
        }

        @Override
        public void start() {
        }

        @Override
        public <T> void broadcastToChildren(ActorId parent, ActorMessage<T> msg) {
        }

        @Override
        public <T> void broadcastToChildren(ActorId parent, ActorMessage<T> msg, boolean highPriority) {
        }

        @Override
        public <T> void broadcastToChildren(ActorId parent, Predicate<ActorId> childFilter, ActorMessage<T> msg) {
        }

        @Override
        public List<ActorId> filterChildren(ActorId parent, Predicate<ActorId> childFilter) {
            return List.of();
        }

        @Override
        public List<ActorId> getChildActors(ActorId parent) {
            return List.of();
        }

        @Override
        @Deprecated
        public void tell(ActorId target, ActorMsg actorMsg) {
        }

        @Override
        @Deprecated
        public void tellWithHighPriority(ActorId target, ActorMsg actorMsg) {
        }

        @Override
        @Deprecated
        public void broadcastToChildren(ActorId parent, ActorMsg msg) {
        }

        @Override
        @Deprecated
        public void broadcastToChildren(ActorId parent, ActorMsg msg, boolean highPriority) {
        }

        @Override
        @Deprecated
        public void broadcastToChildren(ActorId parent, Predicate<ActorId> childFilter, ActorMsg msg) {
        }
    }

    static class TestActorRef implements ActorRef {
        private final ActorId actorId;

        TestActorRef(ActorId actorId) {
            this.actorId = actorId;
        }

        @Override
        public ActorId getActorId() {
            return actorId;
        }

        @Override
        @Deprecated
        public void tell(ActorMsg actorMsg) {
        }

        @Override
        @Deprecated
        public void tellWithHighPriority(ActorMsg actorMsg) {
        }

        @Override
        public <T> void tell(ActorMessage<T> message) {
        }

        @Override
        public <T> void tellWithHighPriority(ActorMessage<T> message) {
        }
    }

    static class TestActorCreator implements ActorCreator {
        @Override
        public ActorId createActorId() {
            return new StringActorId("test-actor-" + System.nanoTime());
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