package me.kuuds.kactor.core;

/**
 * Abstract base class for actors providing default implementations of lifecycle methods.
 * 
 * <p>This class provides:
 * <ul>
 *   <li>Storage for ActorContext (new approach) and ActorCtx (legacy)</li>
 *   <li>Default implementations for start, stop, onMessage, onTimer</li>
 *   <li>Backward compatibility via init(ActorCtx) delegation</li>
 * </ul>
 * 
 * <p>Subclasses can override:
 * <ul>
 *   <li>start(ActorContext) - for initialization with new context</li>
 *   <li>stop() - for cleanup</li>
 *   <li>onMessage(ActorMessage&lt;T&gt;) - for message handling</li>
 *   <li>onTimer(String) - for timer callbacks</li>
 * </ul>
 */
public abstract class AbstractActor implements Actor {

    /**
     * The new ActorContext interface (preferred).
     */
    protected ActorContext context;
    
    /**
     * Legacy ActorCtx for backward compatibility.
     * @deprecated Use {@link #context} instead
     */
    @Deprecated
    protected ActorCtx ctx;

    /**
     * Initializes the actor with the legacy ActorCtx.
     * 
     * <p>This method is kept for backward compatibility.
     * It delegates to start(ActorContext) if the ctx implements ActorContext.
     * 
     * @param ctx the legacy actor context
     * @throws ActorException if initialization fails
     * @deprecated Use {@link #start(ActorContext)} instead
     */
    @Override
    public void init(ActorCtx ctx) throws ActorException {
        this.ctx = ctx;
        // Delegate to new start method if context is available
        if (ctx instanceof ActorContext) {
            start((ActorContext) ctx);
        }
    }

    /**
     * Called when the actor is started with the new ActorContext.
     * 
     * <p>Default implementation stores the context.
     * Subclasses can override to perform additional initialization.
     * 
     * @param context the actor context providing access to actor-specific resources
     * @throws ActorException if start fails
     */
    @Override
    public void start(ActorContext context) throws ActorException {
        this.context = context;
    }

    /**
     * Called when the actor is stopped.
     * 
     * <p>Default implementation is empty.
     * Subclasses can override to perform cleanup.
     * 
     * @throws ActorException if stop fails
     */
    @Override
    public void stop() throws ActorException {
        // Default: no cleanup needed
    }

    /**
     * Processes an incoming message with generic body type.
     * 
     * <p>Default implementation returns false (message not processed).
     * Subclasses must override to handle specific message types.
     * 
     * @param message the message to process
     * @param <T> the message body type
     * @return true if message was processed successfully
     */
    @Override
    public <T> boolean onMessage(ActorMessage<T> message) {
        return false;
    }

    /**
     * Called when a scheduled timer fires.
     * 
     * <p>Default implementation is empty.
     * Subclasses can override to handle timer events.
     * 
     * @param timerId the identifier of the timer that fired
     */
    @Override
    public void onTimer(String timerId) {
        // Default: no action
    }

    /**
     * Returns the ActorRef for this actor.
     * 
     * <p>Prefers the new ActorContext if available, otherwise falls back to legacy ActorCtx.
     * 
     * @return the actor reference
     */
    @Override
    public ActorRef getActorRef() {
        if (context != null) {
            return context.getActorRef();
        }
        return ctx;
    }
}