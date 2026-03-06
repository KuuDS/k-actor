package me.kuuds.kactor.core;

import java.util.concurrent.TimeUnit;

/**
 * Legacy actor message interface.
 * <p>
 * <strong>Deprecated: </strong>Please use {@link ActorMessage} instead.
 * This interface is kept for backwards compatibility only and will be removed in a future version.
 * <p>
 * The new {@link ActorMessage} interface provides a cleaner, generic message model with:
 * - Generic body type ({@code <T>})
 * - Headers using {@code Map<String, String>}
 * - Optional recipient ({@link ActorId})
 * - Delivery options ({@link DeliveryOptions})
 * 
 * @deprecated Use {@link ActorMessage} instead. This will be removed in a future version.
 */
@Deprecated(since = "1.0", forRemoval = true)
public interface ActorMsg {

    String getMsgType();

    /**
     * Executed when the target TbActor is stopped or destroyed.
     * For example, rule node failed to initialize or removed from rule chain.
     * Implementation should cleanup the resources.
     */
    default void onActorStopped(ActorStopReason reason) {
    }
    
    /**
     * Gets the timer ID for timer-based messages.
     * 
     * @return timer ID if this is a timer delivery, null otherwise
     */
    default String getTimerId() {
        return null;
    }
    
    /**
     * Schedules a timer that will deliver this message after the specified delay.
     * 
     * @param context the actor context for scheduling
     * @param delay the delay before delivering the message
     * @param unit the time unit for the delay
     * @param timerId the ID to use for this timer
     */
    default void scheduleTimer(ActorContext context, long delay, TimeUnit unit, String timerId) {
        context.getScheduler().schedule(
            () -> {
                // Create a new ActorMsg that wraps the original with timer info
                ActorMessage<?> wrapped = new ActorMessage<>(
                    this,
                    null,
                    context.getActorRef().getActorId(),
                    new DeliveryOptions(-1, 0, timerId),
                    getMsgType()
                );
                context.getActorRef().tell(wrapped);
            },
            delay,
            unit
        );
    }
}
