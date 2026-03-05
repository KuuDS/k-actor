package me.kuuds.kactor.core;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.jupiter.api.Assertions.*;

class ActorContextTest {

    @Test
    void interface_exists() {
        assertNotNull(ActorContext.class);
    }

    @Test
    void getActorRef_methodExists() throws NoSuchMethodException {
        Method method = ActorContext.class.getMethod("getActorRef");
        assertEquals(ActorRef.class, method.getReturnType());
    }

    @Test
    void getScheduler_methodExists() throws NoSuchMethodException {
        Method method = ActorContext.class.getMethod("getScheduler");
        assertEquals(ScheduledExecutorService.class, method.getReturnType());
    }

    @Test
    void getLogger_methodExists() throws NoSuchMethodException {
        Method method = ActorContext.class.getMethod("getLogger");
        assertEquals(Logger.class, method.getReturnType());
    }

    @Test
    void getService_methodExists() throws NoSuchMethodException {
        Method method = ActorContext.class.getMethod("getService", Class.class);
        assertEquals(Object.class, method.getReturnType());
    }

    @Test
    void actorCtx_isDeprecated() {
        assertTrue(ActorCtx.class.isAnnotationPresent(Deprecated.class));
    }

    @Test
    void actorCtx_extendsActorRef() {
        assertTrue(ActorRef.class.isAssignableFrom(ActorCtx.class));
    }

    @Test
    void actorContext_doesNotExtendActorRef() {
        assertFalse(ActorRef.class.isAssignableFrom(ActorContext.class));
    }

    @Test
    void getService_returnsObject() throws Exception {
        ActorContext context = new MinimalActorContext();
        Object result = context.getService(String.class);
        assertNull(result);
    }

    @Test
    void getScheduler_returnsExecutor() throws Exception {
        ActorContext context = new MinimalActorContext();
        ScheduledExecutorService scheduler = context.getScheduler();
        assertNotNull(scheduler);
    }

    static class MinimalActorContext implements ActorContext {
        @Override
        public ActorRef getActorRef() {
            return null;
        }

        @Override
        public ScheduledExecutorService getScheduler() {
            return java.util.concurrent.Executors.newScheduledThreadPool(1);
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
}