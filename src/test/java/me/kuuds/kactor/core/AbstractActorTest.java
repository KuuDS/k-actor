package me.kuuds.kactor.core;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class AbstractActorTest {

    @Test
    void context_isStored_whenStartIsCalled() throws ActorException {
        TestActor actor = new TestActor();
        ActorContext context = new MinimalActorContext();

        actor.start(context);

        assertNotNull(actor.context);
        assertEquals(context, actor.context);
    }

    @Test
    void getActorRef_returnsContextActorRef_whenContextIsSet() throws ActorException {
        TestActor actor = new TestActor();
        ActorContext context = new MinimalActorContext();

        actor.start(context);

        assertNotNull(actor.getActorRef());
    }

    @Test
    void lifecycleMethods_canBeOverridden() throws ActorException {
        OverrideActor actor = new OverrideActor();
        ActorContext context = new MinimalActorContext();

        actor.start(context);
        actor.onMessage(ActorMessage.builder().body("test").build());
        actor.onTimer("timer1");
        actor.stop();

        assertTrue(actor.startCalled);
        assertTrue(actor.onMessageCalled);
        assertTrue(actor.onTimerCalled);
        assertTrue(actor.stopCalled);
    }

    @Test
    void backwardCompatibility_initStoresCtx() throws ActorException {
        TestActor actor = new TestActor();
        
        actor.init(null);

        // init(null) stores null in ctx - this is the actual behavior
        assertNull(actor.ctx);
    }

    @Test
    void onMessage_returnsFalse_byDefault() {
        TestActor actor = new TestActor();

        ActorMessage<String> msg = ActorMessage.<String>builder()
                .body("test")
                .build();

        boolean result = actor.onMessage(msg);

        assertFalse(result);
    }

    static class TestActor extends AbstractActor {
        @Override
        public boolean process(ActorMsg msg) {
            return false;
        }
    }

    static class OverrideActor extends AbstractActor {
        boolean startCalled = false;
        boolean onMessageCalled = false;
        boolean onTimerCalled = false;
        boolean stopCalled = false;

        @Override
        public void start(ActorContext context) {
            this.context = context;
            startCalled = true;
        }

        @Override
        public <T> boolean onMessage(ActorMessage<T> message) {
            onMessageCalled = true;
            return true;
        }

        @Override
        public void onTimer(String timerId) {
            onTimerCalled = true;
        }

        @Override
        public void stop() {
            stopCalled = true;
        }

        @Override
        public boolean process(ActorMsg msg) {
            return false;
        }
    }

    static class MinimalActorContext implements ActorContext {
        @Override
        public ActorRef getActorRef() {
            return new MinimalActorRef();
        }

        @Override
        public ScheduledExecutorService getScheduler() {
            return Executors.newScheduledThreadPool(1);
        }

        @Override
        public Logger getLogger() {
            return org.slf4j.LoggerFactory.getLogger("test");
        }

        @Override
        public <T> T getService(Class<T> serviceClass) {
            return null;
        }
    }

    static class MinimalActorRef implements ActorRef {
        @Override
        public ActorId getActorId() {
            return new StringActorId("test");
        }

        @Override
        public <T> void tell(ActorMessage<T> message) {
        }

        @Override
        public <T> void tellWithHighPriority(ActorMessage<T> message) {
        }

        @Deprecated
        @Override
        public void tell(ActorMsg actorMsg) {
        }

        @Deprecated
        @Override
        public void tellWithHighPriority(ActorMsg actorMsg) {
        }
    }
}