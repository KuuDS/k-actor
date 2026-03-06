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
package me.kuuds.kactor.system;

import me.kuuds.kactor.core.*;

/**
 * Service interface for actor lifecycle management.
 * 
 * <p>This interface provides methods for:
 * <ul>
 *   <li>Actor creation (root actors and child actors)</li>
 *   <li>Actor registration and deregistration</li>
 *   <li>Actor lifecycle events (start, stop)</li>
 *   <li>Actor lookup and discovery</li>
 *   <li>Supervision strategy handling (init and process failures)</li>
 * </ul>
 * 
 * <p>As per requirements (AGENTS.md line 47), this service
 * does NOT integrate with any DI container.
 * Custom services must be provided through ActorContext.
 */
public interface ActorService {

    /**
     * Starts the actor service and initializes the actor system.
     * 
     * <p>This method:
     * <ul>
     *   <li>Initializes the actor system with provided options</li>
     *   <li>Creates the root actor (app actor)</li>
     *   <li>Sets up dispatchers and scheduler</li>
     * </ul>
     *
     * @param actorSystemOptions the configuration options for the actor system
     * @throws ActorServiceException if initialization fails
     */
    void start(ActorSystemOptions actorSystemOptions);

    /**
     * Stops the actor service and shuts down the actor system.
     * 
     * <p>This method:
     * <ul>
     *   <li>Stops all actors in the system</li>
     *   <li>Shuts down dispatchers and scheduler</li>
     *   <li>Cleans up all resources</li>
     * </ul>
     */
    void stop();

    /**
     * Creates a root actor (top-level actor without parent).
     * 
     * <p>As per requirements, actors go through:
     * <ul>
     *   <li>start() - initialization hook</li>
     *   <li>onMessage() - message processing</li>
     *   <li>stop() - cleanup hook</li>
     * </ul>
     *
     * @param dispatcherId the dispatcher to use for this actor
     * @param creator the actor creator for creating the actor instance
     * @param <C> the actor context type
     * @return the ActorRef for the created actor
     * @throws ActorServiceException if actor creation fails
     */
    <C extends ActorContext> ActorRef createRootActor(String dispatcherId, ActorCreator creator);

    /**
     * Creates a child actor with the given parent actor.
     * 
     * <p>Child actors are part of a hierarchy and are stopped when
     * their parent is stopped (supervision hierarchy).
     *
     * @param dispatcherId the dispatcher to use for this actor
     * @param creator the actor creator for creating the actor instance
     * @param parent the parent actor ID
     * @param <C> the actor context type
     * @return the ActorRef for the created actor
     * @throws ActorServiceException if actor creation fails
     * @throws ActorNotRegisteredException if parent actor is not registered
     */
    <C extends ActorContext> ActorRef createChildActor(String dispatcherId, ActorCreator creator, ActorId parent);

    /**
     * Stops an actor by its ActorRef.
     * 
     * <p>As per requirements section 4, line 52:
     * - stop() hook is called before actor is destroyed
     * - Child actors are also stopped (hierarchical supervision)
     *
     * @param actorRef the reference to the actor to stop
     */
    void stop(ActorRef actorRef);

    /**
     * Stops an actor by its ID.
     * 
     * <p>As per requirements section 4, line 52:
     * - stop() hook is called before actor is destroyed
     * - Child actors are also stopped (hierarchical supervision)
     *
     * @param actorId the ID of the actor to stop
     */
    void stop(ActorId actorId);

    /**
     * Gets an actor by its ID.
     *
     * @param actorId the ID of the actor to look up
     * @return the ActorRef if found, null otherwise
     */
    ActorRef getActor(ActorId actorId);

    /**
     * Gets the system's ActorSystem instance.
     *
     * @return the ActorSystem instance
     */
    ActorSystem getSystem();

    /**
     * Handles initialization failure for an actor.
     * 
     * <p>As per Actor.onInitFailure(), the strategy determines:
     * <ul>
     *   <li>Whether to stop the actor or retry</li>
     *   <li>Delay between retry attempts (if applicable)</li>
     * </ul>
     *
     * @param actorId the ID of the actor that failed to initialize
     * @param strategy the InitFailureStrategy from the actor
     * @param attempt the current initialization attempt number
     */
    void handleInitFailure(ActorId actorId, InitFailureStrategy strategy, int attempt);

    /**
     * Handles message processing failure for an actor.
     * 
     * <p>As per Actor.onProcessFailure(), the strategy determines:
     * <ul>
     *   <li>Whether to stop the actor or resume processing</li>
     *   <li>The actor's state after failure (resume, restart, stop)</li>
     * </ul>
     *
     * @param actorId the ID of the actor that failed to process the message
     * @param strategy the ProcessFailureStrategy from the actor
     */
    void handleProcessFailure(ActorId actorId, ProcessFailureStrategy strategy);
}
