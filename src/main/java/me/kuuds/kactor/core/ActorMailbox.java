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
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class ActorMailbox implements ActorCtx {

    private final Logger log = LoggerFactory.getLogger(this.getClass());
    private static final boolean HIGH_PRIORITY = true;
    private static final boolean NORMAL_PRIORITY = false;

    private static final boolean FREE = false;
    private static final boolean BUSY = true;

    private static final boolean NOT_READY = false;
    private static final boolean READY = true;

    private final ActorSystem system;
    private final ActorSystemOptions settings;
    private final ActorId selfId;
    private final ActorRef parentRef;
    private final Actor actor;
    private final Dispatcher dispatcher;
    private final ConcurrentLinkedQueue<ActorMsg> highPriorityMsgs = new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<ActorMsg> normalPriorityMsgs = new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<ActorMessage<?>> highPriorityActorMessages = new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<ActorMessage<?>> normalPriorityActorMessages = new ConcurrentLinkedQueue<>();
    private final AtomicBoolean busy = new AtomicBoolean(FREE);
    private final AtomicBoolean ready = new AtomicBoolean(NOT_READY);
    private final AtomicBoolean destroyInProgress = new AtomicBoolean();
    private volatile ActorStopReason stopReason;

    public ActorMailbox(ActorSystem system, ActorSystemOptions settings, ActorId selfId, ActorRef parentRef, Actor actor, Dispatcher dispatcher) {
        this.system = system;
        this.settings = settings;
        this.selfId = selfId;
        this.parentRef = parentRef;
        this.actor = actor;
        this.dispatcher = dispatcher;
    }

    public void initActor() {
        dispatcher.getExecutor().execute(() -> tryInit(1));
    }

    private void tryInit(int attempt) {
        try {
            log.debug("[{}] Trying to init actor, attempt: {}", selfId, attempt);
            if (!destroyInProgress.get()) {
                actor.init(this);
                if (!destroyInProgress.get()) {
                    ready.set(READY);
                    tryProcessQueue(false);
                }
            }
        } catch (Throwable t) {
            InitFailureStrategy strategy;
            int attemptIdx = attempt + 1;
            if (isUnrecoverable(t)) {
                strategy = InitFailureStrategy.stop();
            } else {
                log.debug("[{}] Failed to init actor, attempt: {}", selfId, attempt, t);
                strategy = actor.onInitFailure(attempt, t);
            }
            if (strategy.isStop() || (settings.getMaxActorInitAttempts() > 0 && attemptIdx > settings.getMaxActorInitAttempts())) {
                log.info("[{}] Failed to init actor, attempt {}, going to stop attempts.", selfId, attempt, t);
                stopReason = ActorStopReason.INIT_FAILED;
                destroy(t.getCause());
            } else if (strategy.getRetryDelay() > 0) {
                log.info("[{}] Failed to init actor, attempt {}, going to retry in attempts in {}ms", selfId, attempt, strategy.getRetryDelay());
                log.debug("[{}] Error", selfId, t);
                system.getScheduler().schedule(() -> dispatcher.getExecutor().execute(() -> tryInit(attemptIdx)), strategy.getRetryDelay(), TimeUnit.MILLISECONDS);
            } else {
                log.info("[{}] Failed to init actor, attempt {}, going to retry immediately", selfId, attempt);
                log.debug("[{}] Error", selfId, t);
                dispatcher.getExecutor().execute(() -> tryInit(attemptIdx));
            }
        }
    }

    private static boolean isUnrecoverable(Throwable t) {
        if (t instanceof ActorException && t.getCause() != null) {
            t = t.getCause();
        }
        return t instanceof RecoveryAware recoveryAware && recoveryAware.isUnrecoverable();
    }

    private void enqueue(ActorMsg msg, boolean highPriority) {
        if (!destroyInProgress.get()) {
            if (highPriority) {
                highPriorityMsgs.add(msg);
            } else {
                normalPriorityMsgs.add(msg);
            }
            tryProcessQueue(true);
        } else {
            if (highPriority) {
                synchronized (this) {
                    if (stopReason == ActorStopReason.INIT_FAILED) {
                        destroyInProgress.set(false);
                        stopReason = null;
                        initActor();
                    } else {
                        msg.onActorStopped(stopReason);
                    }
                }
            } else {
                msg.onActorStopped(stopReason);
            }
        }
    }

    private void tryProcessQueue(boolean newMsg) {
        if (ready.get() == READY) {
            if (newMsg || !highPriorityMsgs.isEmpty() || !normalPriorityMsgs.isEmpty()
                    || !highPriorityActorMessages.isEmpty() || !normalPriorityActorMessages.isEmpty()) {
                if (busy.compareAndSet(FREE, BUSY)) {
                    dispatcher.getExecutor().execute(this::processMailbox);
                } else {
                    log.trace("[{}] MessageBox is busy, new msg: {}", selfId, newMsg);
                }
            } else {
                log.trace("[{}] MessageBox is empty, new msg: {}", selfId, newMsg);
            }
        } else {
            log.trace("[{}] MessageBox is not ready, new msg: {}", selfId, newMsg);
        }
    }

    private void processMailbox() {
        boolean noMoreElements = false;
        for (int i = 0; i < settings.getActorThroughput(); i++) {
            ActorMsg msg = null;
            ActorMessage<?> actorMsg = null;
            
            msg = highPriorityMsgs.poll();
            if (msg == null) {
                actorMsg = highPriorityActorMessages.poll();
            }
            if (msg == null) {
                msg = normalPriorityMsgs.poll();
            }
            if (msg == null && actorMsg == null) {
                actorMsg = normalPriorityActorMessages.poll();
            }
            
            if (msg != null) {
                try {
                    log.trace("[{}] Going to process message: {}", selfId, msg);
                    actor.process(msg);
                } catch (Throwable t) {
                    log.debug("[{}] Failed to process message: {}", selfId, msg, t);
                    ProcessFailureStrategy strategy = actor.onProcessFailure(msg, t);
                    if (strategy.isStop()) {
                        system.stop(selfId);
                    }
                }
            } else if (actorMsg != null) {
                try {
                    log.trace("[{}] Going to process message: {}", selfId, actorMsg);
                    actor.onMessage(actorMsg);
                } catch (Throwable t) {
                    log.debug("[{}] Failed to process message: {}", selfId, actorMsg, t);
                    ProcessFailureStrategy strategy = actor.onProcessFailure(null, t);
                    if (strategy.isStop()) {
                        system.stop(selfId);
                    }
                }
            } else {
                noMoreElements = true;
                break;
            }
        }
        if (noMoreElements) {
            busy.set(FREE);
            dispatcher.getExecutor().execute(() -> tryProcessQueue(false));
        } else {
            dispatcher.getExecutor().execute(this::processMailbox);
        }
    }

    @Override
    public ActorId getSelf() {
        return selfId;
    }

    @Override
    public ActorRef getParentRef() {
        return parentRef;
    }

    @Override
    public void tell(ActorId target, ActorMsg actorMsg) {
        system.tell(target, actorMsg);
    }

    @Override
    public void broadcastToChildren(ActorMsg msg) {
        broadcastToChildren(msg, false);
    }

    @Override
    public void broadcastToChildren(ActorMsg msg, boolean highPriority) {
        system.broadcastToChildren(selfId, msg, highPriority);
    }

    @Override
    public void broadcastToChildren(ActorMsg msg, Predicate<ActorId> childFilter) {
        system.broadcastToChildren(selfId, childFilter, msg);
    }

    @Override
    public List<ActorId> filterChildren(Predicate<ActorId> childFilter) {
        return system.filterChildren(selfId, childFilter);
    }

    @Override
    public void stop(ActorId target) {
        system.stop(target);
    }

    @Override
    public ActorRef getOrCreateChildActor(ActorId actorId, Supplier<String> dispatcher, Supplier<ActorCreator> creator, Supplier<Boolean> createCondition) {
        ActorRef actorRef = system.getActor(actorId);
        if (actorRef == null && createCondition.get()) {
            return system.createChildActor(dispatcher.get(), creator.get(), selfId);
        } else {
            return actorRef;
        }
    }

    public void destroy(Throwable cause) {
        if (stopReason == null) {
            stopReason = ActorStopReason.STOPPED;
        }
        destroyInProgress.set(true);
        dispatcher.getExecutor().execute(() -> {
            try {
                ready.set(NOT_READY);
                actor.destroy(stopReason, cause);
                highPriorityMsgs.removeIf(msg -> {
                    msg.onActorStopped(stopReason);
                    return true;
                });
                normalPriorityMsgs.removeIf(msg -> {
                    msg.onActorStopped(stopReason);
                    return true;
                });
                highPriorityActorMessages.removeIf(msg -> {
                    msg.onActorStopped(stopReason);
                    return true;
                });
                normalPriorityActorMessages.removeIf(msg -> {
                    msg.onActorStopped(stopReason);
                    return true;
                });
            } catch (Throwable t) {
                log.warn("[{}] Failed to destroy actor: ", selfId, t);
            }
        });
    }

    @Override
    public ActorId getActorId() {
        return selfId;
    }

    @Override
    public void tell(ActorMsg actorMsg) {
        enqueue(actorMsg, NORMAL_PRIORITY);
    }

    @Override
    public void tellWithHighPriority(ActorMsg actorMsg) {
        enqueue(actorMsg, HIGH_PRIORITY);
    }

    @Override
    public <T> void tell(ActorMessage<T> message) {
        enqueueActorMessage(message, false);
    }

    @Override
    public <T> void tellWithHighPriority(ActorMessage<T> message) {
        enqueueActorMessage(message, true);
    }

    private <T> void enqueueActorMessage(ActorMessage<T> message, boolean highPriority) {
        if (!destroyInProgress.get()) {
            if (highPriority) {
                highPriorityActorMessages.add(message);
            } else {
                normalPriorityActorMessages.add(message);
            }
            tryProcessQueue(true);
        } else {
            message.onActorStopped(stopReason);
        }
    }

}
