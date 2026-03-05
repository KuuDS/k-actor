package me.kuuds.kactor.core;

import org.junit.jupiter.api.Test;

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
}