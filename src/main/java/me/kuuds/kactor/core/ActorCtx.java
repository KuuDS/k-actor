package me.kuuds.kactor.core;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * @deprecated Use {@link ActorContext} instead. This interface combines ActorRef
 *             and actor management capabilities. ActorContext provides a cleaner
 *             separation of concerns with dedicated methods for ActorRef, Scheduler,
 *             Logger, and custom service access.
 */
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

}
