package me.kuuds.kactor.core;

/**
 * Core Actor interface defining the actor's lifecycle and message processing.
 * 
 * <p>As per requirements section 4, line 52-53:
 * <ul>
 *   <li>Lifecycle hooks: start, stop, onMessage, onTimer</li>
 *   <li>onTimer is implemented via delayed actor#tellSelf</li>
 * </ul>
 * 
 * <p>Anti-patterns compliance (per AGENTS.md line 47):
 * - No DI container integration
 * 
 * <p>Note: This interface maintains backwards compatibility with init/destroy methods.
 */
public interface Actor {

    /**
     * Processes an incoming message.
     * 
     * <p>This is the legacy message processing method.
     * For new implementations, prefer using onMessage(ActorMessage) instead.
     * 
     * @param msg the message to process
     * @return true if message was processed successfully
     * @deprecated Use {@link #onMessage(ActorMessage)} instead
     */
    @Deprecated
    boolean process(ActorMsg msg);

    /**
     * Returns the ActorRef for this actor.
     * 
     * @return the actor reference
     */
    ActorRef getActorRef();

    /**
     * Initializes the actor with the given context.
     * 
     * <p>This is the legacy initialization method.
     * For new implementations, prefer using start(ActorContext) instead.
     * 
     * @param ctx the actor context
     * @throws ActorException if initialization fails
     * @deprecated Use {@link #start(ActorContext)} instead
     */
    default void init(ActorCtx ctx) throws ActorException {
    }

    /**
     * Destroys the actor with the given stop reason and optional cause.
     * 
     * <p>This is the legacy destruction method.
     * For new implementations, prefer using stop() instead.
     * 
     * @param stopReason the reason for stopping
     * @param cause the cause of stop (may be null)
     * @throws ActorException if destruction fails
     * @deprecated Use {@link #stop()} instead
     */
    default void destroy(ActorStopReason stopReason, Throwable cause) throws ActorException {
    }

    /**
     * Called when the actor is started.
     * 
     * <p>This is the preferred initialization method for new implementations.
     * It provides access to ActorContext for scheduling and service access.
     * 
     * @param context the actor context providing access to actor-specific resources
     * @throws ActorException if start fails
     */
    default void start(ActorContext context) throws ActorException {
    }

    /**
     * Called when the actor is stopped.
     * 
     * <p>This is the preferred destruction method for new implementations.
     * Use this to clean up resources before the actor is destroyed.
     * 
     * @throws ActorException if stop fails
     */
    default void stop() throws ActorException {
    }

    /**
     * Processes an incoming message with generic body type.
     * 
     * <p>As per requirements section 4, line 63-67:
     * - body: T (generic type)
     * - headers: Map&lt;String, String&gt; (JSON serialized)
     * - recipient: ActorId (optional, for intra-process routing)
     * - deliveryOptions: reserved
     * 
     * <p>Anti-patterns (per requirements line 39 and AGENTS.md line 48-49):
     * - No reply/replyTo/sender fields (no send/reply pattern)
     * 
     * @param message the message to process
     * @param <T> the message body type
     * @return true if message was processed successfully
     */
    default <T> boolean onMessage(ActorMessage<T> message) {
        return false;
    }

    /**
     * Called when a scheduled timer fires.
     * 
     * <p>As per requirements section 4, line 53:
     * "onTimer 通过延迟发送 actor#tellSelf 实现"
     * 
     * <p>The timerId identifies which timer triggered this callback.
     * Timers are scheduled through ActorContext.getScheduler().
     * 
     * @param timerId the identifier of the timer that fired
     */
    default void onTimer(String timerId) {
    }

    /**
     * Handles initialization failure.
     * 
     * @param attempt the attempt number
     * @param t the exception that caused the failure
     * @return the strategy for handling the failure
     */
    default InitFailureStrategy onInitFailure(int attempt, Throwable t) {
        return InitFailureStrategy.retryWithDelay(5000L * attempt);
    }

    /**
     * Handles message processing failure.
     * 
     * @param msg the message that failed to process
     * @param t the exception that caused the failure
     * @return the strategy for handling the failure
     */
    default ProcessFailureStrategy onProcessFailure(ActorMsg msg, Throwable t) {
        if (t instanceof Error) {
            return ProcessFailureStrategy.stop();
        } else {
            return ProcessFailureStrategy.resume();
        }
    }
}