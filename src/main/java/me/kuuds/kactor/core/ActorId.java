package me.kuuds.kactor.core;

/**
 * Unique identifier for an Actor.
 * ActorId implementations must properly implement equals, hashCode, and toString
 * to ensure correct identity comparison in actor lookups and message routing.
 */
public interface ActorId {

    /**
     * Returns the unique identifier string for this actor.
     *
     * @return the actor's unique identifier
     */
    String getId();

    /**
     * Compares this ActorId with another object for equality.
     * Two ActorIds are equal if they represent the same actor identity.
     *
     * @param obj the object to compare
     * @return true if equal, false otherwise
     */
    boolean equals(Object obj);

    /**
     * Returns hash code value for this ActorId.
     * Equal ActorIds must have equal hash codes.
     *
     * @return hash code value
     */
    int hashCode();

    /**
     * Returns string representation of this ActorId.
     *
     * @return string representation
     */
    String toString();

}
