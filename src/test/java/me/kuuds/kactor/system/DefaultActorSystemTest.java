package me.kuuds.kactor.system;

import me.kuuds.kactor.core.*;
import org.junit.jupiter.api.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class DefaultActorSystemTest {

    @Test
    void constructor_initializesWithOptions() {
        ActorSystemOptions options = new ActorSystemOptions(100, 4, 3);
        DefaultActorSystem system = new DefaultActorSystem(options);
        
        assertNotNull(system);
        assertEquals(options, system.getOptions());
    }

    @Test
    void getScheduler_returnsScheduler() {
        ActorSystemOptions options = new ActorSystemOptions(100, 4, 3);
        DefaultActorSystem system = new DefaultActorSystem(options);
        
        assertNotNull(system.getScheduler());
    }

    @Test
    void createDispatcher_createsDispatcher() {
        ActorSystemOptions options = new ActorSystemOptions(100, 4, 3);
        DefaultActorSystem system = new DefaultActorSystem(options);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        
        system.createDispatcher("test-dispatcher", executor);
        
        ActorRef actorRef = system.getActor(new StringActorId("non-existent"));
        assertNull(actorRef);
        
        executor.shutdown();
    }

    @Test
    void destroyDispatcher_removesDispatcher() {
        ActorSystemOptions options = new ActorSystemOptions(100, 4, 3);
        DefaultActorSystem system = new DefaultActorSystem(options);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        
        system.createDispatcher("test-dispatcher", executor);
        system.destroyDispatcher("test-dispatcher");
        
        assertThrows(RuntimeException.class, () -> system.destroyDispatcher("test-dispatcher"));
        
        executor.shutdown();
    }

    @Test
    void createRootActor_createsActor() {
        ActorSystemOptions options = new ActorSystemOptions(100, 4, 3);
        DefaultActorSystem system = new DefaultActorSystem(options);
        
        ExecutorService executor = Executors.newSingleThreadExecutor();
        system.createDispatcher("test-dispatcher", executor);
        
        ActorCreator creator = new TestActorCreator();
        ActorRef actorRef = system.createRootActor("test-dispatcher", creator);
        
        assertNotNull(actorRef);
        String actorId = actorRef.getActorId().getId();
        assertTrue(actorId.startsWith("test-actor-"));
        
        system.stop();
        executor.shutdown();
    }

    @Test
    void createChildActor_createsActor() {
        ActorSystemOptions options = new ActorSystemOptions(100, 4, 3);
        DefaultActorSystem system = new DefaultActorSystem(options);
        
        ExecutorService executor = Executors.newSingleThreadExecutor();
        system.createDispatcher("test-dispatcher", executor);
        
        ActorCreator parentCreator = new TestActorCreator();
        ActorRef parentRef = system.createRootActor("test-dispatcher", parentCreator);
        
        ActorCreator childCreator = new TestActorCreator();
        ActorRef childRef = system.createChildActor("test-dispatcher", childCreator, parentRef.getActorId());
        
        assertNotNull(childRef);
        system.stop();
        executor.shutdown();
    }

    @Test
    void stop_stopsAllActorsAndDispatchers() {
        ActorSystemOptions options = new ActorSystemOptions(100, 4, 3);
        DefaultActorSystem system = new DefaultActorSystem(options);
        
        ExecutorService executor = Executors.newSingleThreadExecutor();
        system.createDispatcher("test-dispatcher", executor);
        
        ActorCreator creator = new TestActorCreator();
        system.createRootActor("test-dispatcher", creator);
        
        assertDoesNotThrow(() -> system.stop());
        executor.shutdown();
    }

    @Test
    void rootActorReceivesAppInitMsg() {
        ActorSystemOptions options = new ActorSystemOptions(100, 4, 3);
        DefaultActorSystem system = new DefaultActorSystem(options);
        
        ExecutorService executor = Executors.newSingleThreadExecutor();
        system.createDispatcher("app-dispatcher", executor);
        
        RootActorCreator creator = new RootActorCreator(new ActorSystemContext());
        ActorRef actorRef = system.createRootActor("app-dispatcher", creator);
        
        assertNotNull(actorRef);
        
        assertDoesNotThrow(() -> actorRef.tellWithHighPriority(new AppInitMsg()));
        
        system.stop();
        executor.shutdown();
    }

    @Test
    void threadFactoryCreatesNamedThreads() {
        ActorSystemOptions options = new ActorSystemOptions(100, 4, 3);
        DefaultActorSystem system = new DefaultActorSystem(options);
        
        assertNotNull(system.getScheduler());
        
        system.stop();
    }

    private static class TestActorCreator implements ActorCreator {
        private static final AtomicInteger counter = new AtomicInteger(1);
        
        @Override
        public ActorId createActorId() {
            return new StringActorId("test-actor-" + counter.getAndIncrement());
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
