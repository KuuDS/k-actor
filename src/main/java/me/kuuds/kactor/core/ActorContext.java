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

import org.slf4j.Logger;

import java.util.concurrent.ScheduledExecutorService;

/**
 * Actor context providing access to actor-specific resources and services.
 * 
 * <p>This interface provides:
 * <ul>
 *   <li>Access to the actor's own ActorRef</li>
 *   <li>Scheduler/Timer capabilities for scheduled tasks</li>
 *   <li>Logger for actor-specific logging</li>
 *   <li>Custom service access (no DI container integration)</li>
 * </ul>
 * 
 * <p>Note: This interface does NOT integrate with any DI container.
 * Custom services must be provided by the user's custom context implementation.
 */
public interface ActorContext {

    /**
     * Returns the ActorRef for this actor.
     * 
     * @return the actor's own reference
     */
    ActorRef getActorRef();

    /**
     * Returns the scheduler for scheduling delayed/periodic tasks.
     * 
     * @return the scheduled executor service for this actor
     */
    ScheduledExecutorService getScheduler();

    /**
     * Returns the logger for this actor.
     * 
     * @return the SLF4J logger instance
     */
    Logger getLogger();

    /**
     * Returns a custom service of the specified type.
     * 
     * <p>This method allows access to user-provided services without
     * integrating with a DI container. Services must be provided
     * by the concrete implementation of ActorContext.
     * 
     * @param serviceClass the class of the service to retrieve
     * @param <T> the service type
     * @return the service instance, or null if not available
     */
    <T> T getService(Class<T> serviceClass);
}