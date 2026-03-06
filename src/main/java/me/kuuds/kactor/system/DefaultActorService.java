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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Default implementation of ActorService interface.
 * 
 * <p>This class provides:
 * <ul>
 *   <li>Actor system initialization and shutdown</li>
 *   <li>Actor creation and registration</li>
 *   <li>Actor lifecycle management (start, stop)</li>
 *   <li>Supervision strategy handling (init and process failures)</li>
 * </ul>
 * 
 * <p>As per requirements (AGENTS.md line 47), this service
 * does NOT integrate with any DI container.
 */
public class DefaultActorService implements ActorService {

    private static final Logger log = LoggerFactory.getLogger(DefaultActorService.class);

    public static final String APP_DISPATCHER_NAME = "app-dispatcher";
    public static final String TENANT_DISPATCHER_NAME = "tenant-dispatcher";
    public static final String DEVICE_DISPATCHER_NAME = "device-dispatcher";
    public static final String RULE_DISPATCHER_NAME = "rule-dispatcher";
    public static final String CF_MANAGER_DISPATCHER_NAME = "cf-manager-dispatcher";
    public static final String CF_ENTITY_DISPATCHER_NAME = "cf-entity-dispatcher";

    private ActorSystemContext actorContext;
    private ActorSystem system;
    private ActorRef appActor;
    private final Map<String, ActorRef> actors = new ConcurrentHashMap<>();

    private int actorThroughput = 20;
    private int maxActorInitAttempts = 3;
    private int schedulerPoolSize = 4;
    private int appDispatcherSize = 0;

    public DefaultActorService() {
    }

    public DefaultActorService(ActorSystemContext actorContext) {
        this.actorContext = actorContext;
    }

    @Override
    public void start(ActorSystemOptions actorSystemOptions) {
        log.info("Initializing actor system.");
        actorContext.setActorService(this);
        system = new DefaultActorSystem(actorSystemOptions);

        system.createDispatcher(APP_DISPATCHER_NAME, initDispatcherExecutor(APP_DISPATCHER_NAME, appDispatcherSize));

        actorContext.setActorSystem(system);

        RootActorCreator creator = new RootActorCreator(actorContext);
        appActor = system.createRootActor(APP_DISPATCHER_NAME, creator);
        actorContext.setAppActor(appActor);
        actors.put(appActor.getActorId().getId(), appActor);

        log.info("Actor system initialized.");
    }

    @Override
    public void stop() {
        if (system != null) {
            log.info("Stopping actor system.");
            system.stop();
            system = null;
            appActor = null;
            actors.clear();
            log.info("Actor system stopped.");
        }
    }

    @Override
    public ActorRef createRootActor(String dispatcherId, ActorCreator creator) {
        if (system == null) {
            throw new IllegalStateException("Actor system not initialized. Call start() first.");
        }
        ActorRef actorRef = system.createRootActor(dispatcherId, creator);
        actors.put(actorRef.getActorId().getId(), actorRef);
        log.debug("Created root actor: {}", actorRef.getActorId());
        return actorRef;
    }

    @Override
    public ActorRef createChildActor(String dispatcherId, ActorCreator creator, ActorId parent) {
        if (system == null) {
            throw new IllegalStateException("Actor system not initialized. Call start() first.");
        }
        ActorRef actorRef = system.createChildActor(dispatcherId, creator, parent);
        actors.put(actorRef.getActorId().getId(), actorRef);
        log.debug("Created child actor: {} with parent: {}", actorRef.getActorId(), parent);
        return actorRef;
    }

    @Override
    public void stop(ActorRef actorRef) {
        if (actorRef != null) {
            stop(actorRef.getActorId());
            log.debug("Stopped actor: {}", actorRef.getActorId());
        }
    }

    @Override
    public void stop(ActorId actorId) {
        if (actorId != null) {
            List<ActorId> children = system.getChildActors(actorId);
            for (ActorId child : children) {
                actors.remove(child.getId());
            }
            actors.remove(actorId.getId());
            system.stop(actorId);
            log.debug("Stopped actor: {}", actorId);
        }
    }

    @Override
    public ActorRef getActor(ActorId actorId) {
        if (actorId == null) {
            return null;
        }
        return actors.get(actorId.getId());
    }

    @Override
    public ActorSystem getSystem() {
        return system;
    }

    @Override
    public void handleInitFailure(ActorId actorId, InitFailureStrategy strategy, int attempt) {
        if (strategy.isStop()) {
            log.info("[{}] Init failure strategy: stop actor", actorId);
            stop(actorId);
        } else {
            long retryDelay = strategy.getRetryDelay();
            if (retryDelay > 0) {
                log.info("[{}] Init failure strategy: retry in {}ms, attempt: {}", actorId, retryDelay, attempt);
                system.getScheduler().schedule(
                    () -> {
                        ActorMailbox mailbox = (ActorMailbox) system.getActor(actorId);
                        if (mailbox != null) {
                            mailbox.initActor();
                        }
                    },
                    retryDelay,
                    java.util.concurrent.TimeUnit.MILLISECONDS
                );
            } else {
                log.info("[{}] Init failure strategy: retry immediately, attempt: {}", actorId, attempt);
                ActorMailbox mailbox = (ActorMailbox) system.getActor(actorId);
                if (mailbox != null) {
                    mailbox.initActor();
                }
            }
        }
    }

    @Override
    public void handleProcessFailure(ActorId actorId, ProcessFailureStrategy strategy) {
        if (strategy.isStop()) {
            log.info("[{}] Process failure strategy: stop actor", actorId);
            stop(actorId);
        } else {
            log.debug("[{}] Process failure strategy: resume", actorId);
        }
    }

    private ExecutorService initDispatcherExecutor(String dispatcherName, int poolSize) {
        if (poolSize == 0) {
            int cores = Runtime.getRuntime().availableProcessors();
            poolSize = Math.max(1, cores / 2);
        }
        if (poolSize == 1) {
            return Executors.newSingleThreadExecutor(new NamedThreadFactory(dispatcherName));
        } else {
            return Executors.newWorkStealingPool(poolSize);
        }
    }

    public void sendAppInitMsg() {
        log.info("Sending application init message to actor system");
        if (appActor != null) {
            appActor.tellWithHighPriority(ActorMessage.<AppInitMsg>builder()
                    .body(new AppInitMsg())
                    .build());
        }
    }

    public void setActorContext(ActorSystemContext actorContext) {
        this.actorContext = actorContext;
    }

    public void setActorThroughput(int actorThroughput) {
        this.actorThroughput = actorThroughput;
    }

    public void setMaxActorInitAttempts(int maxActorInitAttempts) {
        this.maxActorInitAttempts = maxActorInitAttempts;
    }

    public void setSchedulerPoolSize(int schedulerPoolSize) {
        this.schedulerPoolSize = schedulerPoolSize;
    }

    public void setAppDispatcherSize(int appDispatcherSize) {
        this.appDispatcherSize = appDispatcherSize;
    }

    public ActorSystemContext getActorContext() {
        return actorContext;
    }

    public ActorRef getAppActor() {
        return appActor;
    }

    private static class NamedThreadFactory implements ThreadFactory {

        private final String namePrefix;
        private final AtomicInteger threadNumber = new AtomicInteger(1);

        public NamedThreadFactory(String namePrefix) {
            this.namePrefix = namePrefix;
        }

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, namePrefix + "-" + threadNumber.getAndIncrement());
            if (t.isDaemon()) {
                t.setDaemon(false);
            }
            if (t.getPriority() != Thread.NORM_PRIORITY) {
                t.setPriority(Thread.NORM_PRIORITY);
            }
            return t;
        }
    }
}
