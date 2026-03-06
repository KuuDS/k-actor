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

import me.kuuds.kactor.core.AbstractActor;
import me.kuuds.kactor.core.ActorMsg;
import me.kuuds.kactor.core.ActorMessage;
import me.kuuds.kactor.core.ActorSystemContext;
import me.kuuds.kactor.core.ProcessFailureStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class ContextAwareActor<C extends ActorSystemContext> extends AbstractActor {

    private final Logger log = LoggerFactory.getLogger(getClass());

    protected final ActorSystemContext systemContext;

    public ContextAwareActor(ActorSystemContext systemContext) {
        super();
        this.systemContext = systemContext;
    }

    @Override
    public boolean process(ActorMsg msg) {
        if (log.isDebugEnabled()) {
            log.debug("Processing msg: {}", msg);
        }
        if (msg instanceof ActorMessage) {
            ActorMessage<?> actorMsg = (ActorMessage<?>) msg;
            if (!doProcessMessage(actorMsg)) {
                log.warn("Unprocessed message: {}!", actorMsg);
            }
        } else if (!doProcess(msg)) {
            log.warn("Unprocessed message: {}!", msg);
        }
        return false;
    }

    protected abstract boolean doProcess(ActorMsg msg);

    protected boolean doProcessMessage(ActorMessage<?> msg) {
        return doProcess(msg);
    }

    @Override
    public ProcessFailureStrategy onProcessFailure(ActorMsg msg, Throwable t) {
        log.debug("[{}] Processing failure for msg {}", getActorRef().getActorId(), msg, t);
        return doProcessFailure(t);
    }

    protected ProcessFailureStrategy doProcessFailure(Throwable t) {
        if (t instanceof Error) {
            return ProcessFailureStrategy.stop();
        } else {
            return ProcessFailureStrategy.resume();
        }
    }
}
