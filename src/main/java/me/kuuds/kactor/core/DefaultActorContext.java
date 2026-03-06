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

import org.slf4j.LoggerFactory;

/**
 * Default implementation of ActorContext interface.
 * 
 * <p>This class provides access to actor-specific resources including:
 * <ul>
 *   <li>ActorRef for this actor</li>
 *   <li>ScheduledExecutorService for timer tasks</li>
 *   <li>Logger for actor-specific logging</li>
 *   <li>Service access for custom services</li>
 * </ul>
 */
public class DefaultActorContext implements ActorContext {

    private final ActorMailbox mailbox;
    private final ActorSystem system;

    public DefaultActorContext(ActorMailbox mailbox, ActorSystem system) {
        this.mailbox = mailbox;
        this.system = system;
    }

    @Override
    public ActorRef getActorRef() {
        return mailbox;
    }

    @Override
    public java.util.concurrent.ScheduledExecutorService getScheduler() {
        return system.getScheduler();
    }

    @Override
    public org.slf4j.Logger getLogger() {
        return LoggerFactory.getLogger(mailbox.getActorId().getClass().getSimpleName() + "-" + mailbox.getActorId().getId());
    }

    @Override
    public <T> T getService(Class<T> serviceClass) {
        return null;
    }
}
