package me.kuuds.kactor.core;

import java.util.Objects;

/**
 * Options for message delivery configuration.
 * <p>
 * Currently reserved for future implementation of timeout and priority settings.
 * Exact semantics are pending clarification (see requirements section 8, open issue 1).
 */
public class DeliveryOptions {

    private final long timeoutMillis;
    private final int priority;
    private final String timerId;

    /**
     * Creates a new DeliveryOptions instance.
     *
     * @param timeoutMillis the delivery timeout in milliseconds, use -1 for no timeout
     * @param priority the message priority (higher value = higher priority), 0 is default
     */
    public DeliveryOptions(long timeoutMillis, int priority) {
        this(timeoutMillis, priority, null);
    }

    public DeliveryOptions(long timeoutMillis, int priority, String timerId) {
        this.timeoutMillis = timeoutMillis;
        this.priority = priority;
        this.timerId = timerId;
    }

    /**
     * Returns the delivery timeout in milliseconds.
     * <p>
     * A value of -1 indicates no timeout.
     *
     * @return timeout in milliseconds, -1 for no timeout
     */
    public long getTimeoutMillis() {
        return timeoutMillis;
    }

    /**
     * Returns the message priority.
     *
     * @return priority value (higher value = higher priority)
     */
    public int getPriority() {
        return priority;
    }

    public String getTimerId() {
        return timerId;
    }

    /**
     * Returns default DeliveryOptions with no timeout and default priority.
     *
     * @return default DeliveryOptions instance
     */
    public static DeliveryOptions defaults() {
        return new DeliveryOptions(-1L, 0);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryOptions)) {
            return false;
        }
        DeliveryOptions that = (DeliveryOptions) o;
        return timeoutMillis == that.timeoutMillis && priority == that.priority && Objects.equals(timerId, that.timerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(timeoutMillis, priority, timerId);
    }

    @Override
    public String toString() {
        return "DeliveryOptions{" +
                "timeoutMillis=" + timeoutMillis +
                ", priority=" + priority +
                ", timerId='" + timerId + '\'' +
                '}';
    }
}
