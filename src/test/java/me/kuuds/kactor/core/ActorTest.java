package me.kuuds.kactor.core;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ActorTest {

    @Test
    void actorInterface_hasStartMethod() throws NoSuchMethodException {
        Method startMethod = Actor.class.getMethod("start", ActorContext.class);
        assertNotNull(startMethod);
    }

    @Test
    void actorInterface_hasStopMethod() throws NoSuchMethodException {
        Method stopMethod = Actor.class.getMethod("stop");
        assertNotNull(stopMethod);
    }

    @Test
    void actorInterface_hasOnMessageMethod() throws NoSuchMethodException {
        Method onMessageMethod = Actor.class.getMethod("onMessage", ActorMessage.class);
        assertNotNull(onMessageMethod);
        assertEquals(boolean.class, onMessageMethod.getReturnType());
    }

    @Test
    void actorInterface_hasOnTimerMethod() throws NoSuchMethodException {
        Method onTimerMethod = Actor.class.getMethod("onTimer", String.class);
        assertNotNull(onTimerMethod);
    }

    @Test
    void actorInterface_hasProcessMethod() throws NoSuchMethodException {
        Method processMethod = Actor.class.getMethod("process", ActorMsg.class);
        assertNotNull(processMethod);
    }

    @Test
    void actorInterface_hasGetActorRefMethod() throws NoSuchMethodException {
        Method getActorRefMethod = Actor.class.getMethod("getActorRef");
        assertNotNull(getActorRefMethod);
    }

    @Test
    void onMessage_isGeneric() throws NoSuchMethodException {
        Method onMessage = Actor.class.getMethod("onMessage", ActorMessage.class);
        assertTrue(onMessage.getReturnType().equals(boolean.class));
    }

    @Test
    void onMessage_acceptsActorMessageWithGenericBody() {
        TestActor actor = new TestActor();
        
        ActorMessage<String> message = ActorMessage.<String>builder()
                .body("test-body")
                .headers(new HashMap<>())
                .build();
        
        boolean result = actor.onMessage(message);
        assertTrue(result);
        assertEquals("test-body", actor.lastReceivedBody);
    }

    @Test
    void onMessage_acceptsActorMessageWithIntegerBody() {
        TestActor actor = new TestActor();
        
        ActorMessage<Integer> message = ActorMessage.<Integer>builder()
                .body(42)
                .headers(new HashMap<>())
                .build();
        
        boolean result = actor.onMessage(message);
        assertTrue(result);
        assertEquals(Integer.valueOf(42), actor.lastReceivedIntegerBody);
    }

    @Test
    void onTimer_triggersCallback() {
        TestActor actor = new TestActor();
        
        actor.onTimer("timer-1");
        assertEquals("timer-1", actor.lastTimerId);
        
        actor.onTimer("timer-2");
        assertEquals("timer-2", actor.lastTimerId);
    }

    @Test
    void defaultOnMessage_returnsFalse() {
        Actor actor = new Actor() {
            @Override
            public boolean process(ActorMsg msg) {
                return false;
            }
            
            @Override
            public ActorRef getActorRef() {
                return null;
            }
        };
        ActorMessage<String> message = ActorMessage.<String>builder()
                .body("test")
                .build();
        
        boolean result = actor.onMessage(message);
        assertFalse(result);
    }

    @Test
    void defaultOnTimer_doesNothing() {
        Actor actor = new Actor() {
            @Override
            public boolean process(ActorMsg msg) {
                return false;
            }
            
            @Override
            public ActorRef getActorRef() {
                return null;
            }
        };
        
        assertDoesNotThrow(() -> actor.onTimer("any-timer"));
    }

    @Test
    void backwardsCompatibility_initMethodExists() throws NoSuchMethodException {
        Method initMethod = Actor.class.getMethod("init", ActorCtx.class);
        assertNotNull(initMethod);
    }

    @Test
    void backwardsCompatibility_destroyMethodExists() throws NoSuchMethodException {
        Method destroyMethod = Actor.class.getMethod("destroy", ActorStopReason.class, Throwable.class);
        assertNotNull(destroyMethod);
    }

    @Test
    void startMethod_hasActorContextParameter() throws NoSuchMethodException {
        Method startMethod = Actor.class.getMethod("start", ActorContext.class);
        assertEquals(ActorContext.class, startMethod.getParameterTypes()[0]);
    }

    @Test
    void stopMethod_hasNoParameters() throws NoSuchMethodException {
        Method stopMethod = Actor.class.getMethod("stop");
        assertEquals(0, stopMethod.getParameterCount());
    }

    static class TestActor implements Actor {
        String lastReceivedBody;
        Integer lastReceivedIntegerBody;
        String lastTimerId;

        @Override
        public boolean process(ActorMsg msg) {
            return false;
        }

        @Override
        public ActorRef getActorRef() {
            return null;
        }

        @Override
        public <T> boolean onMessage(ActorMessage<T> message) {
            if (message.getBody() instanceof String) {
                lastReceivedBody = (String) message.getBody();
            } else if (message.getBody() instanceof Integer) {
                lastReceivedIntegerBody = (Integer) message.getBody();
            }
            return true;
        }

        @Override
        public void onTimer(String timerId) {
            this.lastTimerId = timerId;
        }
    }
}