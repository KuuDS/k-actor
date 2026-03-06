package me.kuuds.kactor.core;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

@Deprecated
public interface ActorCtx extends ActorRef {

    ActorId getSelf();

    ActorRef getParentRef();

    void tell(ActorId target, ActorMsg msg);

    void stop(ActorId target);

    ActorRef getOrCreateChildActor(ActorId actorId, Supplier<String> dispatcher, Supplier<ActorCreator> creator, Supplier<Boolean> createCondition);

    void broadcastToChildren(ActorMsg msg);

    void broadcastToChildren(ActorMsg msg, boolean highPriority);

    void broadcastToChildren(ActorMsg msg, Predicate<ActorId> childFilter);

    List<ActorId> filterChildren(Predicate<ActorId> childFilter);

    default java.util.concurrent.ScheduledExecutorService getScheduler() {
        throw new UnsupportedOperationException();
    }

    default org.slf4j.Logger getLogger() {
        throw new UnsupportedOperationException();
    }

    default <T> T getService(Class<T> serviceClass) {
        throw new UnsupportedOperationException();
    }

}
