package me.kuuds.kactor.core;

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

}
