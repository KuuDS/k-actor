package me.kuuds.kactor.core;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ActorMessageTest {

    @Test
    void constructor_setsAllFields() {
        ActorId recipient = new StringActorId("recipient-1");
        DeliveryOptions options = new DeliveryOptions(5000L, 10);
        Map<String, String> headers = new HashMap<>();
        headers.put("key1", "value1");

        ActorMessage<String> message = new ActorMessage<>("body-content", headers, recipient, options);

        assertEquals("body-content", message.getBody());
        assertEquals(headers, message.getHeaders());
        assertEquals(recipient, message.getRecipient());
        assertEquals(options, message.getDeliveryOptions());
    }

    @Test
    void builder_setsAllFields() {
        ActorId recipient = new StringActorId("recipient-1");
        DeliveryOptions options = new DeliveryOptions(3000L, 5);
        Map<String, String> headers = new HashMap<>();
        headers.put("header-key", "header-value");

        ActorMessage<Integer> message = ActorMessage.<Integer>builder()
                .body(42)
                .headers(headers)
                .recipient(recipient)
                .deliveryOptions(options)
                .build();

        assertEquals(Integer.valueOf(42), message.getBody());
        assertEquals(headers, message.getHeaders());
        assertEquals(recipient, message.getRecipient());
        assertEquals(options, message.getDeliveryOptions());
    }

    @Test
    void builder_nullRecipientAllowed() {
        DeliveryOptions options = DeliveryOptions.defaults();
        Map<String, String> headers = new HashMap<>();

        ActorMessage<String> message = ActorMessage.<String>builder()
                .body("test")
                .headers(headers)
                .recipient(null)
                .deliveryOptions(options)
                .build();

        assertNull(message.getRecipient());
    }

    @Test
    void builder_minimalConfiguration() {
        ActorMessage<String> message = ActorMessage.<String>builder()
                .body("simple-body")
                .build();

        assertEquals("simple-body", message.getBody());
        assertNull(message.getHeaders());
        assertNull(message.getRecipient());
        assertNull(message.getDeliveryOptions());
    }

    @Test
    void equals_sameContent_returnsTrue() {
        ActorId recipient = new StringActorId("actor-1");
        DeliveryOptions options = new DeliveryOptions(1000L, 1);
        Map<String, String> headers1 = new HashMap<>();
        headers1.put("k", "v");
        Map<String, String> headers2 = new HashMap<>();
        headers2.put("k", "v");

        ActorMessage<String> msg1 = new ActorMessage<>("body", headers1, recipient, options);
        ActorMessage<String> msg2 = new ActorMessage<>("body", headers2, recipient, options);

        assertEquals(msg1, msg2);
    }

    @Test
    void equals_differentBody_returnsFalse() {
        ActorId recipient = new StringActorId("actor-1");
        DeliveryOptions options = new DeliveryOptions(1000L, 1);
        Map<String, String> headers = new HashMap<>();

        ActorMessage<String> msg1 = new ActorMessage<>("body1", headers, recipient, options);
        ActorMessage<String> msg2 = new ActorMessage<>("body2", headers, recipient, options);

        assertNotEquals(msg1, msg2);
    }

    @Test
    void equals_differentHeaders_returnsFalse() {
        ActorId recipient = new StringActorId("actor-1");
        DeliveryOptions options = new DeliveryOptions(1000L, 1);

        Map<String, String> headers1 = new HashMap<>();
        headers1.put("k1", "v1");
        Map<String, String> headers2 = new HashMap<>();
        headers2.put("k2", "v2");

        ActorMessage<String> msg1 = new ActorMessage<>("body", headers1, recipient, options);
        ActorMessage<String> msg2 = new ActorMessage<>("body", headers2, recipient, options);

        assertNotEquals(msg1, msg2);
    }

    @Test
    void equals_differentRecipient_returnsFalse() {
        DeliveryOptions options = new DeliveryOptions(1000L, 1);
        Map<String, String> headers = new HashMap<>();

        ActorId recipient1 = new StringActorId("actor-1");
        ActorId recipient2 = new StringActorId("actor-2");

        ActorMessage<String> msg1 = new ActorMessage<>("body", headers, recipient1, options);
        ActorMessage<String> msg2 = new ActorMessage<>("body", headers, recipient2, options);

        assertNotEquals(msg1, msg2);
    }

    @Test
    void equals_differentDeliveryOptions_returnsFalse() {
        ActorId recipient = new StringActorId("actor-1");
        Map<String, String> headers = new HashMap<>();

        DeliveryOptions options1 = new DeliveryOptions(1000L, 1);
        DeliveryOptions options2 = new DeliveryOptions(2000L, 2);

        ActorMessage<String> msg1 = new ActorMessage<>("body", headers, recipient, options1);
        ActorMessage<String> msg2 = new ActorMessage<>("body", headers, recipient, options2);

        assertNotEquals(msg1, msg2);
    }

    @Test
    void equals_null_returnsFalse() {
        ActorMessage<String> message = new ActorMessage<>("body", new HashMap<>(), null, null);
        assertNotEquals(message, null);
    }

    @Test
    void equals_differentType_returnsFalse() {
        ActorMessage<String> message = new ActorMessage<>("body", new HashMap<>(), null, null);
        assertNotEquals(message, "different-type");
    }

    @Test
    void equals_isReflexive() {
        ActorMessage<String> message = new ActorMessage<>("body", new HashMap<>(), null, null);
        assertEquals(message, message);
    }

    @Test
    void equals_isSymmetric() {
        ActorId recipient = new StringActorId("actor-1");
        DeliveryOptions options = new DeliveryOptions(1000L, 1);
        Map<String, String> headers = new HashMap<>();

        ActorMessage<String> msg1 = new ActorMessage<>("body", headers, recipient, options);
        ActorMessage<String> msg2 = new ActorMessage<>("body", headers, recipient, options);

        assertEquals(msg1, msg2);
        assertEquals(msg2, msg1);
    }

    @Test
    void equals_isTransitive() {
        ActorId recipient = new StringActorId("actor-1");
        DeliveryOptions options = new DeliveryOptions(1000L, 1);
        Map<String, String> headers = new HashMap<>();

        ActorMessage<String> msg1 = new ActorMessage<>("body", headers, recipient, options);
        ActorMessage<String> msg2 = new ActorMessage<>("body", headers, recipient, options);
        ActorMessage<String> msg3 = new ActorMessage<>("body", headers, recipient, options);

        assertEquals(msg1, msg2);
        assertEquals(msg2, msg3);
        assertEquals(msg1, msg3);
    }

    @Test
    void hashCode_consistentWithEquals() {
        ActorId recipient = new StringActorId("actor-1");
        DeliveryOptions options = new DeliveryOptions(1000L, 1);
        Map<String, String> headers1 = new HashMap<>();
        headers1.put("k", "v");
        Map<String, String> headers2 = new HashMap<>();
        headers2.put("k", "v");

        ActorMessage<String> msg1 = new ActorMessage<>("body", headers1, recipient, options);
        ActorMessage<String> msg2 = new ActorMessage<>("body", headers2, recipient, options);

        if (msg1.equals(msg2)) {
            assertEquals(msg1.hashCode(), msg2.hashCode());
        }
    }

    @Test
    void toString_containsInformation() {
        ActorId recipient = new StringActorId("actor-1");
        DeliveryOptions options = new DeliveryOptions(1000L, 1);
        Map<String, String> headers = new HashMap<>();
        headers.put("key", "value");

        ActorMessage<String> message = new ActorMessage<>("body", headers, recipient, options);
        String toString = message.toString();

        assertTrue(toString.contains("ActorMessage"));
        assertTrue(toString.contains("body"));
        assertTrue(toString.contains("headers"));
        assertTrue(toString.contains("actor-1"));
        assertTrue(toString.contains("DeliveryOptions"));
    }

    @Test
    void genericBodyType_worksWithDifferentTypes() {
        ActorMessage<String> stringMsg = ActorMessage.<String>builder()
                .body("string-body")
                .build();

        ActorMessage<Integer> intMsg = ActorMessage.<Integer>builder()
                .body(42)
                .build();

        ActorMessage<Map<String, Object>> mapMsg = ActorMessage.<Map<String, Object>>builder()
                .body(new HashMap<String, Object>())
                .build();

        assertEquals("string-body", stringMsg.getBody());
        assertEquals(Integer.valueOf(42), intMsg.getBody());
        assertNotNull(mapMsg.getBody());
    }

    @Test
    void headersCanBeNull() {
        ActorMessage<String> message = ActorMessage.<String>builder()
                .body("test")
                .headers(null)
                .build();

        assertNull(message.getHeaders());
    }

    @Test
    void deliveryOptionsCanBeNull() {
        ActorMessage<String> message = ActorMessage.<String>builder()
                .body("test")
                .deliveryOptions(null)
                .build();

        assertNull(message.getDeliveryOptions());
    }
}
