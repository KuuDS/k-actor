/**
 * Copyright © 2016-2025 The Thingsboard Authors
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package me.kuuds.kactor.system;

import me.kuuds.kactor.core.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class DefaultActorSystem implements ActorSystem {

    private final Logger log = LoggerFactory.getLogger(DefaultActorSystem.class);
    private final ConcurrentMap<String, Dispatcher> dispatchers = new ConcurrentHashMap<>();
    private final ConcurrentMap<ActorId, ActorMailbox> actors = new ConcurrentHashMap<>();
    private final ConcurrentMap<ActorId, ReentrantLock> actorCreationLocks = new ConcurrentHashMap<>();
    private final ConcurrentMap<ActorId, Set<ActorId>> parentChildMap = new ConcurrentHashMap<>();

    private final ActorSystemOptions options;
    private final ScheduledExecutorService scheduler;

    public DefaultActorSystem(ActorSystemOptions options) {
        this.options = options;
        this.scheduler = Executors.newScheduledThreadPool(options.getSchedulerPoolSize(), new ThreadFactory() {

            private final AtomicInteger threadNumber = new AtomicInteger(1);

            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "actor-system-scheduler" + threadNumber.getAndIncrement());
                if (t.isDaemon())
                    t.setDaemon(false);
                if (t.getPriority() != Thread.NORM_PRIORITY)
                    t.setPriority(Thread.NORM_PRIORITY);
                return t;
            }
        });
    }

    public ActorSystemOptions getOptions() {
        return options;
    }

    public ScheduledExecutorService getScheduler() {
        return scheduler;
    }

    @Override
    public void createDispatcher(String dispatcherId, ExecutorService executor) {
        Dispatcher current = dispatchers.putIfAbsent(dispatcherId, new Dispatcher(dispatcherId, executor));
        if (current != null) {
            throw new RuntimeException("Dispatcher with id [" + dispatcherId + "] is already registered!");
        }
    }

    @Override
    public void destroyDispatcher(String dispatcherId) {
        Dispatcher dispatcher = dispatchers.remove(dispatcherId);
        if (dispatcher != null) {
            dispatcher.getExecutor().shutdownNow();
        } else {
            throw new RuntimeException("Dispatcher with id [" + dispatcherId + "] is not registered!");
        }
    }

    @Override
    public ActorRef getActor(ActorId actorId) {
        return actors.get(actorId);
    }

    @Override
    public ActorRef createRootActor(String dispatcherId, ActorCreator creator) {
        return createActor(dispatcherId, creator, null);
    }

    @Override
    public ActorRef createChildActor(String dispatcherId, ActorCreator creator, ActorId parent) {
        return createActor(dispatcherId, creator, parent);
    }

    private ActorRef createActor(String dispatcherId, ActorCreator creator, ActorId parent) {
        Dispatcher dispatcher = dispatchers.get(dispatcherId);
        if (dispatcher == null) {
            log.warn("Dispatcher with id [{}] is not registered!", dispatcherId);
            throw new RuntimeException("Dispatcher with id [" + dispatcherId + "] is not registered!");
        }

        ActorId actorId = creator.createActorId();
        ActorMailbox actorMailbox = actors.get(actorId);
        if (actorMailbox != null) {
            log.debug("Actor with id [{}] is already registered!", actorId);
        } else {
            Lock actorCreationLock = actorCreationLocks.computeIfAbsent(actorId, id -> new ReentrantLock());
            actorCreationLock.lock();
            try {
                actorMailbox = actors.get(actorId);
                if (actorMailbox == null) {
                    log.debug("Creating actor with id [{}]!", actorId);
                    Actor actor = creator.createActor();
                    ActorRef parentRef = null;
                    if (parent != null) {
                        parentRef = getActor(parent);
                        if (parentRef == null) {
                            throw new ActorNotRegisteredException(parent, "Parent Actor with id [" + parent + "] is not registered!");
                        }
                    }
                    ActorMailbox mailbox = new ActorMailbox(this, options, actorId, parentRef, actor, dispatcher);
                    actors.put(actorId, mailbox);
                    mailbox.initActor();
                    actorMailbox = mailbox;
                    if (parent != null) {
                        parentChildMap.computeIfAbsent(parent, id -> ConcurrentHashMap.newKeySet()).add(actorId);
                    }
                } else {
                    log.debug("Actor with id [{}] is already registered!", actorId);
                }
            } finally {
                actorCreationLock.unlock();
                actorCreationLocks.remove(actorId);
            }
        }
        return actorMailbox;
    }

    @Override
    public void tellWithHighPriority(ActorId target, ActorMsg actorMsg) {
        tell(target, actorMsg, true);
    }

    @Override
    public void tell(ActorId target, ActorMsg actorMsg) {
        tell(target, actorMsg, false);
    }

    @Override
    public <T> void tellWithHighPriority(ActorId target, ActorMessage<T> message) {
        tellActorMessage(target, message, true);
    }

    @Override
    public <T> void tell(ActorId target, ActorMessage<T> message) {
        tellActorMessage(target, message, false);
    }

    private <T> void tellActorMessage(ActorId target, ActorMessage<T> message, boolean highPriority) {
        ActorMailbox mailbox = actors.get(target);
        if (mailbox == null) {
            throw new ActorNotRegisteredException(target, "Actor with id [" + target + "] is not registered!");
        }
        if (highPriority) {
            mailbox.tellWithHighPriority(message);
        } else {
            mailbox.tell(message);
        }
    }

    private void tell(ActorId target, ActorMsg actorMsg, boolean highPriority) {
        ActorMailbox mailbox = actors.get(target);
        if (mailbox == null) {
            throw new ActorNotRegisteredException(target, "Actor with id [" + target + "] is not registered!");
        }
        if (highPriority) {
            mailbox.tellWithHighPriority(actorMsg);
        } else {
            mailbox.tell(actorMsg);
        }
    }


    @Override
    public void broadcastToChildren(ActorId parent, ActorMsg msg) {
        broadcastToChildren(parent, id -> true, msg, false);
    }

    @Override
    public void broadcastToChildren(ActorId parent, ActorMsg msg, boolean highPriority) {
        broadcastToChildren(parent, id -> true, msg, highPriority);
    }

    @Override
    public void broadcastToChildren(ActorId parent, Predicate<ActorId> childFilter, ActorMsg msg) {
        broadcastToChildren(parent, childFilter, msg, false);
    }

    @Override
    public <T> void broadcastToChildren(ActorId parent, ActorMessage<T> msg) {
        broadcastToChildrenActorMessage(parent, id -> true, msg, false);
    }

    @Override
    public <T> void broadcastToChildren(ActorId parent, ActorMessage<T> msg, boolean highPriority) {
        broadcastToChildrenActorMessage(parent, id -> true, msg, highPriority);
    }

    @Override
    public <T> void broadcastToChildren(ActorId parent, Predicate<ActorId> childFilter, ActorMessage<T> msg) {
        broadcastToChildrenActorMessage(parent, childFilter, msg, false);
    }

    private void broadcastToChildren(ActorId parent, Predicate<ActorId> childFilter, ActorMsg msg, boolean highPriority) {
        Set<ActorId> children = parentChildMap.get(parent);
        if (children != null) {
            children.stream().filter(childFilter).forEach(id -> {
                try {
                    tell(id, msg, highPriority);
                } catch (ActorNotRegisteredException e) {
                    log.warn("Actor is missing for {}", id);
                }
            });
        }
    }

    private <T> void broadcastToChildrenActorMessage(ActorId parent, Predicate<ActorId> childFilter, ActorMessage<T> msg, boolean highPriority) {
        Set<ActorId> children = parentChildMap.get(parent);
        if (children != null) {
            children.stream().filter(childFilter).forEach(id -> {
                try {
                    tellActorMessage(id, msg, highPriority);
                } catch (ActorNotRegisteredException e) {
                    log.warn("Actor is missing for {}", id);
                }
            });
        }
    }

    @Override
    public List<ActorId> filterChildren(ActorId parent, Predicate<ActorId> childFilter) {
        Set<ActorId> children = parentChildMap.get(parent);
        if (children != null) {
            return children.stream().filter(childFilter).collect(Collectors.toList());
        } else {
            return Collections.emptyList();
        }
    }

    @Override
    public List<ActorId> getChildActors(ActorId parent) {
        Set<ActorId> children = parentChildMap.get(parent);
        if (children != null) {
            return new java.util.ArrayList<>(children);
        } else {
            return Collections.emptyList();
        }
    }

    @Override
    public void stop(ActorRef actorRef) {
        stop(actorRef.getActorId());
    }

    @Override
    public void stop(ActorId actorId) {
        Set<ActorId> children = parentChildMap.remove(actorId);
        if (children != null) {
            for (ActorId child : children) {
                stop(child);
            }
        }
        parentChildMap.values().forEach(parentChildren -> parentChildren.remove(actorId));

        ActorMailbox mailbox = actors.remove(actorId);
        if (mailbox != null) {
            mailbox.destroy(null);
        }
    }

    @Override
    public void stop() {
        dispatchers.values().forEach(dispatcher -> {
            dispatcher.getExecutor().shutdown();
            try {
                dispatcher.getExecutor().awaitTermination(3, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                log.warn("[{}] Failed to stop dispatcher", dispatcher.getDispatcherId(), e);
            }
        });
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
        actors.clear();
    }

}
