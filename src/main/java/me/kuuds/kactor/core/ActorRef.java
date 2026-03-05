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

/**
 * Reference to an Actor for message delivery and addressing.
 * <p>
 * Per requirements (section 4, line 51):
 * - Used for message delivery and addressing
 * - Does not directly expose Actor instance
 * <p>
 * Anti-patterns avoided (per AGENTS.md line 48):
 * - No request-reply patterns
 * - No Pub/Sub patterns
 */
public interface ActorRef {

    /**
     * Returns the unique identifier of this actor.
     *
     * @return the ActorId
     */
    ActorId getActorId();

    /**
     * Sends a message to this actor using the legacy ActorMsg interface.
     * <p>
     * <strong>Deprecated: </strong>Please use {@link #tell(ActorMessage)} instead.
     * This method is kept for backwards compatibility only.
     *
     * @param actorMsg the legacy message
     * @deprecated Use {@link #tell(ActorMessage)} instead
     */
    @Deprecated(since = "1.0", forRemoval = true)
    void tell(ActorMsg actorMsg);

    /**
     * Sends a high-priority message to this actor using the legacy ActorMsg interface.
     * <p>
     * <strong>Deprecated: </strong>Please use {@link #tellWithHighPriority(ActorMessage)} instead.
     * This method is kept for backwards compatibility only.
     *
     * @param actorMsg the legacy message
     * @deprecated Use {@link #tellWithHighPriority(ActorMessage)} instead
     */
    @Deprecated(since = "1.0", forRemoval = true)
    void tellWithHighPriority(ActorMsg actorMsg);

    /**
     * Sends a message to this actor (fire-and-forget).
     * <p>
     * This is the primary method for sending messages to actors.
     * Per requirements (section 4, line 68), no request-response pattern is provided.
     *
     * @param message the message to send (ActorMessage with generic body type)
     * @param <T> the message body type
     */
    <T> void tell(ActorMessage<T> message);

    /**
     * Sends a high-priority message to this actor (fire-and-forget).
     * <p>
     * High-priority messages are processed before normal messages.
     *
     * @param message the message to send (ActorMessage with generic body type)
     * @param <T> the message body type
     */
    <T> void tellWithHighPriority(ActorMessage<T> message);

}