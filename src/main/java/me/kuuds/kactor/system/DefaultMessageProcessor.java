package me.kuuds.kactor.system;

import me.kuuds.kactor.core.ActorMessage;
import me.kuuds.kactor.core.ActorMsg;
import me.kuuds.kactor.core.ActorRef;
import me.kuuds.kactor.core.ActorId;

/**
 * Default implementation of MessageProcessor for message dispatching.
 * <p>
 * This processor handles message dispatching from mailboxes to actors
 * with ordering guarantees using the existing mailbox infrastructure.
 */
class DefaultMessageProcessor implements MessageProcessor {

    @Override
    public void process(DefaultActorSystem system, ActorMsg msg) {
        ActorId recipient = getRecipientFromMsg(msg);
        if (recipient != null) {
            ActorRef actorRef = system.getActor(recipient);
            if (actorRef != null) {
                actorRef.tell(msg);
            }
        }
    }

    @Override
    public <T> void process(DefaultActorSystem system, ActorMessage<T> message) {
        ActorId recipient = message.getRecipient();
        if (recipient != null) {
            ActorRef actorRef = system.getActor(recipient);
            if (actorRef != null) {
                actorRef.tell(message);
            }
        }
    }

    private ActorId getRecipientFromMsg(ActorMsg msg) {
        if (msg instanceof ActorMessage) {
            return ((ActorMessage<?>) msg).getRecipient();
        }
        return null;
    }
}
