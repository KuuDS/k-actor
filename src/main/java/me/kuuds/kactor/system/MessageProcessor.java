package me.kuuds.kactor.system;

import me.kuuds.kactor.core.ActorMessage;
import me.kuuds.kactor.core.ActorMsg;

/**
 * Message processor for dispatching messages to actors.
 * <p>
 * This interface defines the contract for message processing in the actor system.
 * Implementations are responsible for:
 * <ul>
 *   <li>Dispatching messages from mailboxes to actors</li>
 *   <li>Ensuring message ordering (same actor messages processed in order)</li>
 *   <li>Integrating with Dispatcher's ExecutorService for thread pool management</li>
 *   <li>Handling both ActorMsg (legacy) and ActorMessage (new) message types</li>
 * </ul>
 */
public interface MessageProcessor {

    /**
     * Processes a legacy ActorMsg message.
     * 
     * @param system the actor system
     * @param msg the legacy message to process
     * @deprecated Use {@link #process(DefaultActorSystem, ActorMessage)} instead
     */
    @Deprecated(since = "1.0", forRemoval = true)
    void process(DefaultActorSystem system, ActorMsg msg);

    /**
     * Processes a generic ActorMessage.
     * 
     * @param system the actor system
     * @param message the message to process
     * @param <T> the message body type
     */
    <T> void process(DefaultActorSystem system, ActorMessage<T> message);

}
