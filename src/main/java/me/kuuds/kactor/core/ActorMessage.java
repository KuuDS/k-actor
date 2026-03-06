package me.kuuds.kactor.core;

import java.util.Map;
import java.util.Objects;

/**
 * Generic message container for actor communication.
 * <p>
 * Implements the message model as specified in requirements section 4, line 63-67:
 * - body: T (generic type)
 * - headers: Map<String, String> (JSON serialized)
 * - recipient: ActorId (optional, for intra-process routing)
 * - deliveryOptions: reserved (timeout, priority, etc.)
 * 
 * Anti-patterns avoided (per requirements line 39 and AGENTS.md line 48-49):
 * - No reply/replyTo/sender fields (no send/reply pattern)
 * - No codec extension SPI
 */
public class ActorMessage<T> implements ActorMsg {

    private final T body;
    private final Map<String, String> headers;
    private final ActorId recipient;
    private final DeliveryOptions deliveryOptions;
    private final String msgType;

    /**
     * Creates a new ActorMessage instance.
     *
     * @param body the message body payload
     * @param headers the message headers (Map<String, String> for JSON serialization)
     * @param recipient the recipient ActorId (null if not specified)
     * @param deliveryOptions delivery configuration options
     */
    public ActorMessage(T body, Map<String, String> headers, ActorId recipient, DeliveryOptions deliveryOptions) {
        this.body = body;
        this.headers = headers;
        this.recipient = recipient;
        this.deliveryOptions = deliveryOptions;
        this.msgType = body != null ? body.getClass().getName() : "unknown";
    }

    /**
     * Creates a new ActorMessage with a specific message type.
     *
     * @param body the message body payload
     * @param headers the message headers (Map<String, String> for JSON serialization)
     * @param recipient the recipient ActorId (null if not specified)
     * @param deliveryOptions delivery configuration options
     * @param msgType the message type string
     */
    public ActorMessage(T body, Map<String, String> headers, ActorId recipient, DeliveryOptions deliveryOptions, String msgType) {
        this.body = body;
        this.headers = headers;
        this.recipient = recipient;
        this.deliveryOptions = deliveryOptions;
        this.msgType = msgType != null ? msgType : (body != null ? body.getClass().getName() : "unknown");
    }

    /**
     * Returns the message body payload.
     *
     * @return the message body
     */
    public T getBody() {
        return body;
    }

    /**
     * Returns the message headers.
     * <p>
     * Headers use Map<String, String> with JSON serialization as per requirements line 40.
     *
     * @return the headers map
     */
    public Map<String, String> getHeaders() {
        return headers;
    }

    /**
     * Returns the recipient ActorId.
     * <p>
     * Optional field for intra-process routing as per requirements line 66.
     *
     * @return the recipient ActorId, or null if not specified
     */
    public ActorId getRecipient() {
        return recipient;
    }

    /**
     * Returns the delivery options.
     * <p>
     * Currently reserved for timeout and priority settings as per requirements line 67.
     *
     * @return the delivery options
     */
    public DeliveryOptions getDeliveryOptions() {
        return deliveryOptions;
    }

    /**
     * Creates a new ActorMessage builder.
     *
     * @param <R> the body type
     * @return a new builder instance
     */
    public static <R> Builder<R> builder() {
        return new Builder<>();
    }

    /**
     * Builder for ActorMessage instances.
     *
     * @param <T> the body type
     */
    public static class Builder<T> {

        private T body;
        private Map<String, String> headers;
        private ActorId recipient;
        private DeliveryOptions deliveryOptions;

        public Builder<T> body(T body) {
            this.body = body;
            return this;
        }

        public Builder<T> headers(Map<String, String> headers) {
            this.headers = headers;
            return this;
        }

        public Builder<T> recipient(ActorId recipient) {
            this.recipient = recipient;
            return this;
        }

        public Builder<T> deliveryOptions(DeliveryOptions deliveryOptions) {
            this.deliveryOptions = deliveryOptions;
            return this;
        }

        public ActorMessage<T> build() {
            return new ActorMessage<>(body, headers, recipient, deliveryOptions, null);
        }
    }

    @Override
    public String getMsgType() {
        return msgType;
    }

    @Override
    public void onActorStopped(ActorStopReason reason) {
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ActorMessage<?>)) {
            return false;
        }
        ActorMessage<?> that = (ActorMessage<?>) o;
        return Objects.equals(body, that.body) &&
                Objects.equals(headers, that.headers) &&
                Objects.equals(recipient, that.recipient) &&
                Objects.equals(deliveryOptions, that.deliveryOptions);
    }

    @Override
    public int hashCode() {
        return Objects.hash(body, headers, recipient, deliveryOptions);
    }

    @Override
    public String toString() {
        return "ActorMessage{" +
                "body=" + body +
                ", headers=" + headers +
                ", recipient=" + recipient +
                ", deliveryOptions=" + deliveryOptions +
                '}';
    }
}
