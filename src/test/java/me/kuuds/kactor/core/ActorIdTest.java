package me.kuuds.kactor.core;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ActorIdTest {

    @Test
    void getId_returnsCorrectValue() {
        ActorId actorId = new StringActorId("test-actor-1");
        assertEquals("test-actor-1", actorId.getId());
    }

    @Test
    void equals_sameId_returnsTrue() {
        ActorId id1 = new StringActorId("actor-1");
        ActorId id2 = new StringActorId("actor-1");
        assertEquals(id1, id2);
    }

    @Test
    void equals_differentId_returnsFalse() {
        ActorId id1 = new StringActorId("actor-1");
        ActorId id2 = new StringActorId("actor-2");
        assertNotEquals(id1, id2);
    }

    @Test
    void equals_null_returnsFalse() {
        ActorId actorId = new StringActorId("actor-1");
        assertNotEquals(actorId, null);
    }

    @Test
    void equals_differentType_returnsFalse() {
        ActorId actorId = new StringActorId("actor-1");
        assertNotEquals(actorId, "actor-1");
    }

    @Test
    void hashCode_sameId_equalHashCodes() {
        ActorId id1 = new StringActorId("actor-1");
        ActorId id2 = new StringActorId("actor-1");
        assertEquals(id1.hashCode(), id2.hashCode());
    }

    @Test
    void hashCode_differentId_differentHashCodes() {
        ActorId id1 = new StringActorId("actor-1");
        ActorId id2 = new StringActorId("actor-2");
        assertNotEquals(id1.hashCode(), id2.hashCode());
    }

    @Test
    void toString_returnsIdValue() {
        ActorId actorId = new StringActorId("my-actor");
        assertEquals("my-actor", actorId.toString());
    }

    @Test
    void equals_isReflexive() {
        ActorId actorId = new StringActorId("actor-1");
        assertEquals(actorId, actorId);
    }

    @Test
    void equals_isSymmetric() {
        ActorId id1 = new StringActorId("actor-1");
        ActorId id2 = new StringActorId("actor-1");
        assertEquals(id1, id2);
        assertEquals(id2, id1);
    }

    @Test
    void equals_isTransitive() {
        ActorId id1 = new StringActorId("actor-1");
        ActorId id2 = new StringActorId("actor-1");
        ActorId id3 = new StringActorId("actor-1");
        assertEquals(id1, id2);
        assertEquals(id2, id3);
        assertEquals(id1, id3);
    }

    @Test
    void hashCode_consistentWithEquals() {
        ActorId id1 = new StringActorId("actor-1");
        ActorId id2 = new StringActorId("actor-1");
        if (id1.equals(id2)) {
            assertEquals(id1.hashCode(), id2.hashCode());
        }
    }

    // UUIDActorId Tests

    @Test
    void uuidActorId_getId_returnsCorrectValue() {
        UUID uuid = UUID.randomUUID();
        ActorId actorId = new UUIDActorId(uuid);
        assertEquals(uuid.toString(), actorId.getId());
    }

    @Test
    void uuidActorId_fromString_getId_returnsCorrectValue() {
        String uuidString = "550e8400-e29b-41d4-a716-446655440000";
        ActorId actorId = new UUIDActorId(uuidString);
        assertEquals(uuidString, actorId.getId());
    }

    @Test
    void uuidActorId_randomUUID_notNull() {
        ActorId actorId = new UUIDActorId();
        assertNotNull(actorId.getId());
    }

    @Test
    void uuidActorId_equals_sameId_returnsTrue() {
        UUID uuid = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        ActorId id1 = new UUIDActorId(uuid);
        ActorId id2 = new UUIDActorId(uuid);
        assertEquals(id1, id2);
    }

    @Test
    void uuidActorId_equals_differentUUID_returnsFalse() {
        UUID uuid1 = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        UUID uuid2 = UUID.fromString("660e8400-e29b-41d4-a716-446655440001");
        ActorId id1 = new UUIDActorId(uuid1);
        ActorId id2 = new UUIDActorId(uuid2);
        assertNotEquals(id1, id2);
    }

    @Test
    void uuidActorId_equals_null_returnsFalse() {
        ActorId actorId = new UUIDActorId(UUID.randomUUID());
        assertNotEquals(actorId, null);
    }

    @Test
    void uuidActorId_equals_differentType_returnsFalse() {
        ActorId actorId = new UUIDActorId(UUID.randomUUID());
        assertNotEquals(actorId, UUID.randomUUID().toString());
    }

    @Test
    void uuidActorId_hashCode_sameId_equalHashCodes() {
        UUID uuid = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        ActorId id1 = new UUIDActorId(uuid);
        ActorId id2 = new UUIDActorId(uuid);
        assertEquals(id1.hashCode(), id2.hashCode());
    }

    @Test
    void uuidActorId_hashCode_differentId_differentHashCodes() {
        UUID uuid1 = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        UUID uuid2 = UUID.fromString("660e8400-e29b-41d4-a716-446655440001");
        ActorId id1 = new UUIDActorId(uuid1);
        ActorId id2 = new UUIDActorId(uuid2);
        assertNotEquals(id1.hashCode(), id2.hashCode());
    }

    @Test
    void uuidActorId_toString_returnsUUIDString() {
        String uuidString = "550e8400-e29b-41d4-a716-446655440000";
        ActorId actorId = new UUIDActorId(uuidString);
        assertEquals(uuidString, actorId.toString());
    }

    @Test
    void uuidActorId_equals_isReflexive() {
        ActorId actorId = new UUIDActorId(UUID.randomUUID());
        assertEquals(actorId, actorId);
    }

    @Test
    void uuidActorId_equals_isSymmetric() {
        UUID uuid = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        ActorId id1 = new UUIDActorId(uuid);
        ActorId id2 = new UUIDActorId(uuid);
        assertEquals(id1, id2);
        assertEquals(id2, id1);
    }

    @Test
    void uuidActorId_equals_isTransitive() {
        UUID uuid = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        ActorId id1 = new UUIDActorId(uuid);
        ActorId id2 = new UUIDActorId(uuid);
        ActorId id3 = new UUIDActorId(uuid);
        assertEquals(id1, id2);
        assertEquals(id2, id3);
        assertEquals(id1, id3);
    }

    @Test
    void uuidActorId_hashCode_consistentWithEquals() {
        UUID uuid = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        ActorId id1 = new UUIDActorId(uuid);
        ActorId id2 = new UUIDActorId(uuid);
        if (id1.equals(id2)) {
            assertEquals(id1.hashCode(), id2.hashCode());
        }
    }

    @Test
    void uuidActorId_constructorWithUUID_nullUUID_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new UUIDActorId((UUID) null));
    }

    @Test
    void uuidActorId_constructorWithString_nullString_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new UUIDActorId((String) null));
    }

    @Test
    void uuidActorId_constructorWithString_invalidUUID_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new UUIDActorId("not-a-valid-uuid"));
    }

    @Test
    void uuidActorId_stringConstructor_differentFormat_sameUUID_returnsTrue() {
        String uuidString = "550e8400-e29b-41d4-a716-446655440000";
        ActorId id1 = new UUIDActorId(uuidString);
        ActorId id2 = new UUIDActorId(UUID.fromString(uuidString));
        assertEquals(id1, id2);
    }

    @Test
    void uuidActorId_differentInstances_sameUUID_equals() {
        String uuidString = "550e8400-e29b-41d4-a716-446655440000";
        ActorId id1 = new UUIDActorId(uuidString);
        ActorId id2 = new UUIDActorId(uuidString);
        assertEquals(id1, id2);
    }
}