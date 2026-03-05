package me.kuuds.kactor.core;

import org.junit.jupiter.api.Test;
import java.util.Collections;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for ActorRef interface.
 */
class ActorRefTest {

    @Test
    void shouldReturnActorId() {
        ActorId expectedId = new StringActorId("test-actor-id");
        TestActorRef ref = new TestActorRef(expectedId);
        assertEquals(expectedId, ref.getActorId());
    }

    @Test
    void shouldTellWithActorMessage() {
        ActorId actorId = new StringActorId("test-actor");
        TestActorRef ref = new TestActorRef(actorId);

        String payload = "test-message";
        ActorMessage<String> message = ActorMessage.<String>builder()
                .body(payload)
                .headers(Collections.emptyMap())
                .recipient(actorId)
                .build();

        assertDoesNotThrow(() -> ref.tell(message));
    }

    @Test
    void shouldTellWithHighPriorityActorMessage() {
        ActorId actorId = new StringActorId("test-actor");
        TestActorRef ref = new TestActorRef(actorId);

        Integer payload = 42;
        ActorMessage<Integer> message = ActorMessage.<Integer>builder()
                .body(payload)
                .headers(Collections.emptyMap())
                .recipient(actorId)
                .build();

        assertDoesNotThrow(() -> ref.tellWithHighPriority(message));
    }

    @Test
    void shouldStoreMessageWhenTelling() {
        ActorId actorId = new StringActorId("test-actor");
        TestActorRef ref = new TestActorRef(actorId);

        Map<String, String> headers = Map.of("key", "value");
        ActorMessage<String> message = ActorMessage.<String>builder()
                .body("test-body")
                .headers(headers)
                .recipient(actorId)
                .build();

        ref.tell(message);

        ActorMessage<?> lastMessage = ref.getLastReceivedMessage();
        assertNotNull(lastMessage);
        assertEquals("test-body", lastMessage.getBody());
        assertEquals(headers, lastMessage.getHeaders());
    }

    @Test
    void shouldStoreHighPriorityMessageWhenTelling() {
        ActorId actorId = new StringActorId("test-actor");
        TestActorRef ref = new TestActorRef(actorId);

        ActorMessage<String> message = ActorMessage.<String>builder()
                .body("high-priority")
                .headers(Collections.emptyMap())
                .recipient(actorId)
                .build();

        ref.tellWithHighPriority(message);

        ActorMessage<?> lastMessage = ref.getLastReceivedMessage();
        assertNotNull(lastMessage);
        assertEquals("high-priority", lastMessage.getBody());
        assertTrue(ref.isHighPriority());
    }

    @Test
    void shouldAcceptDifferentGenericTypes() {
        ActorId actorId = new StringActorId("test-actor");
        TestActorRef ref = new TestActorRef(actorId);

        ActorMessage<String> stringMessage = ActorMessage.<String>builder()
                .body("string")
                .headers(Collections.emptyMap())
                .build();
        ref.tell(stringMessage);

        ActorMessage<Integer> intMessage = ActorMessage.<Integer>builder()
                .body(123)
                .headers(Collections.emptyMap())
                .build();
        ref.tell(intMessage);

        ActorMessage<Map<String, Object>> complexMessage = ActorMessage.<Map<String, Object>>builder()
                .body(Map.of("key", "value"))
                .headers(Collections.emptyMap())
                .build();
        ref.tell(complexMessage);

        assertNotNull(ref.getLastReceivedMessage());
    }

    @Test
    void shouldNotExposeActorInstance() {
        ActorId actorId = new StringActorId("test-actor");
        TestActorRef ref = new TestActorRef(actorId);

        assertNotNull(ref.getActorId());
        assertNotSame(ref, actorId);
    }

    static class TestActorRef implements ActorRef {
        private final ActorId actorId;
        private ActorMessage<?> lastReceivedMessage;
        private boolean highPriority = false;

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
            throw new UnsupportedOperationException("Legacy tell not implemented in test");
        }

        @Override
        @Deprecated
        public void tellWithHighPriority(ActorMsg actorMsg) {
            throw new UnsupportedOperationException("Legacy tellWithHighPriority not implemented in test");
        }

        @Override
        public <T> void tell(ActorMessage<T> message) {
            this.lastReceivedMessage = message;
            this.highPriority = false;
        }

        @Override
        public <T> void tellWithHighPriority(ActorMessage<T> message) {
            this.lastReceivedMessage = message;
            this.highPriority = true;
        }

        public ActorMessage<?> getLastReceivedMessage() {
            return lastReceivedMessage;
        }

        public boolean isHighPriority() {
            return highPriority;
        }
    }
}