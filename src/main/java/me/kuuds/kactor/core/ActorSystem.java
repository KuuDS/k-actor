/**
 * Copyright © 2016-2025 The Thingsboard Authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package me.kuuds.kactor.core;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.function.Predicate;

/**
 * Main entry point for the Actor System.
 * <p>
 * Per requirements (AGENTS.md line 33):
 * - ActorSystem should be an interface in core package
 * - Main entry point for actor system
 * <p>
 * Provides methods for:
 * - Actor creation (root actors and child actors)
 * - System lifecycle management (start, stop)
 * - System-level service access (scheduler, dispatchers)
 * - Message sending (tell, broadcast)
 * - Actor management (get, stop, filter)
 */
public interface ActorSystem {

    /**
     * Returns the scheduler for scheduling tasks in actors.
     *
     * @return the scheduled executor service
     */
    ScheduledExecutorService getScheduler();

    /**
     * Creates a dispatcher with the given ID and executor service.
     *
     * @param dispatcherId the unique identifier for the dispatcher
     * @param executor the executor service to use for the dispatcher
     */
    void createDispatcher(String dispatcherId, ExecutorService executor);

    /**
     * Destroys a dispatcher with the given ID.
     *
     * @param dispatcherId the unique identifier for the dispatcher
     */
    void destroyDispatcher(String dispatcherId);

    /**
     * Gets the ActorRef for the actor with the given ID.
     *
     * @param actorId the actor identifier
     * @return the ActorRef, or null if not found
     */
    ActorRef getActor(ActorId actorId);

    /**
     * Creates a root actor (top-level actor without parent).
     *
     * @param dispatcherId the dispatcher to use for this actor
     * @param creator the actor creator
     * @return the ActorRef for the created actor
     */
    ActorRef createRootActor(String dispatcherId, ActorCreator creator);

    /**
     * Creates a child actor with the given parent.
     *
     * @param dispatcherId the dispatcher to use for this actor
     * @param creator the actor creator
     * @param parent the parent actor ID
     * @return the ActorRef for the created actor
     */
    ActorRef createChildActor(String dispatcherId, ActorCreator creator, ActorId parent);

    /**
     * Creates an actor using the provided creator.
     * <p>
     * This is the primary method for creating actors in the system.
     *
     * @param creator the actor creator
     * @param dispatcherId the dispatcher to use for this actor
     * @return the ActorRef for the created actor
     */
    default ActorRef createActor(ActorCreator creator, String dispatcherId) {
        throw new UnsupportedOperationException("Use createRootActor or createChildActor instead");
    }

    /**
     * Sends a message to the actor with the given ID.
     * <p>
     * This is the primary method for sending messages using ActorMessage.
     *
     * @param target the target actor ID
     * @param message the message to send (ActorMessage with generic body type)
     * @param <T> the message body type
     */
    default <T> void tell(ActorId target, ActorMessage<T> message) {
        throw new UnsupportedOperationException("Use deprecated tell(ActorId, ActorMsg) for now");
    }

    /**
     * Sends a high-priority message to the actor with the given ID.
     * <p>
     * High-priority messages are processed before normal messages.
     *
     * @param target the target actor ID
     * @param message the message to send (ActorMessage with generic body type)
     * @param <T> the message body type
     */
    default <T> void tellWithHighPriority(ActorId target, ActorMessage<T> message) {
        throw new UnsupportedOperationException("Use deprecated tellWithHighPriority(ActorId, ActorMsg) for now");
    }

    /**
     * Stops the actor referenced by the given ActorRef.
     *
     * @param actorRef the reference to the actor to stop
     */
    void stop(ActorRef actorRef);

    /**
     * Stops the actor with the given ID.
     *
     * @param actorId the ID of the actor to stop
     */
    void stop(ActorId actorId);

    /**
     * Stops all actors in the system.
     * <p>
     * This shuts down the entire actor system.
     */
    void stop();

    /**
     * Starts the actor system.
     * <p>
     * Initializes all system components and starts the root actor.
     */
    default void start() {
    }

    /**
     * Broadcasts a message to all children of the given parent actor.
     *
     * @param parent the parent actor ID
     * @param msg the message to broadcast (ActorMessage with generic body type)
     * @param <T> the message body type
     */
    default <T> void broadcastToChildren(ActorId parent, ActorMessage<T> msg) {
        throw new UnsupportedOperationException("Use deprecated broadcastToChildren(ActorId, ActorMsg) for now");
    }

    /**
     * Broadcasts a high-priority message to all children of the given parent actor.
     *
     * @param parent the parent actor ID
     * @param msg the message to broadcast (ActorMessage with generic body type)
     * @param <T> the message body type
     */
    default <T> void broadcastToChildren(ActorId parent, ActorMessage<T> msg, boolean highPriority) {
        throw new UnsupportedOperationException("Use deprecated broadcastToChildren(ActorId, ActorMsg, boolean) for now");
    }

    /**
     * Broadcasts a message to children of the given parent actor that match the filter.
     *
     * @param parent the parent actor ID
     * @param childFilter the filter to select children
     * @param msg the message to broadcast (ActorMessage with generic body type)
     * @param <T> the message body type
     */
    default <T> void broadcastToChildren(ActorId parent, Predicate<ActorId> childFilter, ActorMessage<T> msg) {
        throw new UnsupportedOperationException("Use deprecated broadcastToChildren(ActorId, Predicate, ActorMsg) for now");
    }

    /**
     * Filters children of the given parent actor that match the filter.
     *
     * @param parent the parent actor ID
     * @param childFilter the filter to select children
     * @return list of matching child actor IDs
     */
    List<ActorId> filterChildren(ActorId parent, Predicate<ActorId> childFilter);

    List<ActorId> getChildActors(ActorId parent);

    // ============================================================================
    // Legacy methods using deprecated ActorMsg interface - kept for backwards compatibility
    // ============================================================================

    /**
     * Sends a message to the actor with the given ID using the legacy ActorMsg interface.
     * <p>
     * <strong>Deprecated: </strong>Please use {@link #tell(ActorId, ActorMessage)} instead.
     * This method is kept for backwards compatibility only.
     *
     * @param target the target actor ID
     * @param actorMsg the legacy message
     * @deprecated Use {@link #tell(ActorId, ActorMessage)} instead
     */
    @Deprecated(since = "1.0", forRemoval = true)
    void tell(ActorId target, ActorMsg actorMsg);

    /**
     * Sends a high-priority message to the actor with the given ID using the legacy ActorMsg interface.
     * <p>
     * <strong>Deprecated: </strong>Please use {@link #tellWithHighPriority(ActorId, ActorMessage)} instead.
     * This method is kept for backwards compatibility only.
     *
     * @param target the target actor ID
     * @param actorMsg the legacy message
     * @deprecated Use {@link #tellWithHighPriority(ActorId, ActorMessage)} instead
     */
    @Deprecated(since = "1.0", forRemoval = true)
    void tellWithHighPriority(ActorId target, ActorMsg actorMsg);

    /**
     * Broadcasts a message to all children of the given parent actor using the legacy ActorMsg interface.
     * <p>
     * <strong>Deprecated: </strong>Please use {@link #broadcastToChildren(ActorId, ActorMessage)} instead.
     * This method is kept for backwards compatibility only.
     *
     * @param parent the parent actor ID
     * @param msg the legacy message
     * @deprecated Use {@link #broadcastToChildren(ActorId, ActorMessage)} instead
     */
    @Deprecated(since = "1.0", forRemoval = true)
    void broadcastToChildren(ActorId parent, ActorMsg msg);

    /**
     * Broadcasts a message to all children of the given parent actor using the legacy ActorMsg interface.
     * <p>
     * <strong>Deprecated: </strong>Please use {@link #broadcastToChildren(ActorId, ActorMessage, boolean)} instead.
     * This method is kept for backwards compatibility only.
     *
     * @param parent the parent actor ID
     * @param msg the legacy message
     * @param highPriority whether to send as high priority
     * @deprecated Use {@link #broadcastToChildren(ActorId, ActorMessage, boolean)} instead
     */
    @Deprecated(since = "1.0", forRemoval = true)
    void broadcastToChildren(ActorId parent, ActorMsg msg, boolean highPriority);

    /**
     * Broadcasts a message to children of the given parent actor that match the filter using the legacy ActorMsg interface.
     * <p>
     * <strong>Deprecated: </strong>Please use {@link #broadcastToChildren(ActorId, Predicate, ActorMessage)} instead.
     * This method is kept for backwards compatibility only.
     *
     * @param parent the parent actor ID
     * @param childFilter the filter to select children
     * @param msg the legacy message
     * @deprecated Use {@link #broadcastToChildren(ActorId, Predicate, ActorMessage)} instead
     */
    @Deprecated(since = "1.0", forRemoval = true)
    void broadcastToChildren(ActorId parent, Predicate<ActorId> childFilter, ActorMsg msg);
}