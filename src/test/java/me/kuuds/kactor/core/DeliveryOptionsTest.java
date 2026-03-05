package me.kuuds.kactor.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DeliveryOptionsTest {

    @Test
    void constructor_setsTimeoutAndPriority() {
        DeliveryOptions options = new DeliveryOptions(5000L, 10);

        assertEquals(5000L, options.getTimeoutMillis());
        assertEquals(10, options.getPriority());
    }

    @Test
    void constructor_allowsNegativeTimeoutForNoTimeout() {
        DeliveryOptions options = new DeliveryOptions(-1L, 0);

        assertEquals(-1L, options.getTimeoutMillis());
    }

    @Test
    void constructor_allowsZeroPriority() {
        DeliveryOptions options = new DeliveryOptions(1000L, 0);

        assertEquals(0, options.getPriority());
    }

    @Test
    void constructor_allowsNegativePriority() {
        DeliveryOptions options = new DeliveryOptions(1000L, -5);

        assertEquals(-5, options.getPriority());
    }

    @Test
    void constructor_allowsHighPriority() {
        DeliveryOptions options = new DeliveryOptions(1000L, 100);

        assertEquals(100, options.getPriority());
    }

    @Test
    void defaults_returnsNoTimeoutAndZeroPriority() {
        DeliveryOptions options = DeliveryOptions.defaults();

        assertEquals(-1L, options.getTimeoutMillis());
        assertEquals(0, options.getPriority());
    }

    @Test
    void equals_sameValues_returnsTrue() {
        DeliveryOptions options1 = new DeliveryOptions(1000L, 5);
        DeliveryOptions options2 = new DeliveryOptions(1000L, 5);

        assertEquals(options1, options2);
    }

    @Test
    void equals_differentTimeout_returnsFalse() {
        DeliveryOptions options1 = new DeliveryOptions(1000L, 5);
        DeliveryOptions options2 = new DeliveryOptions(2000L, 5);

        assertNotEquals(options1, options2);
    }

    @Test
    void equals_differentPriority_returnsFalse() {
        DeliveryOptions options1 = new DeliveryOptions(1000L, 5);
        DeliveryOptions options2 = new DeliveryOptions(1000L, 10);

        assertNotEquals(options1, options2);
    }

    @Test
    void equals_differentTimeoutAndPriority_returnsFalse() {
        DeliveryOptions options1 = new DeliveryOptions(1000L, 5);
        DeliveryOptions options2 = new DeliveryOptions(2000L, 10);

        assertNotEquals(options1, options2);
    }

    @Test
    void equals_null_returnsFalse() {
        DeliveryOptions options = new DeliveryOptions(1000L, 5);
        assertNotEquals(options, null);
    }

    @Test
    void equals_differentType_returnsFalse() {
        DeliveryOptions options = new DeliveryOptions(1000L, 5);
        assertNotEquals(options, "different-type");
    }

    @Test
    void equals_isReflexive() {
        DeliveryOptions options = new DeliveryOptions(1000L, 5);
        assertEquals(options, options);
    }

    @Test
    void equals_isSymmetric() {
        DeliveryOptions options1 = new DeliveryOptions(1000L, 5);
        DeliveryOptions options2 = new DeliveryOptions(1000L, 5);

        assertEquals(options1, options2);
        assertEquals(options2, options1);
    }

    @Test
    void equals_isTransitive() {
        DeliveryOptions options1 = new DeliveryOptions(1000L, 5);
        DeliveryOptions options2 = new DeliveryOptions(1000L, 5);
        DeliveryOptions options3 = new DeliveryOptions(1000L, 5);

        assertEquals(options1, options2);
        assertEquals(options2, options3);
        assertEquals(options1, options3);
    }

    @Test
    void hashCode_consistentWithEquals() {
        DeliveryOptions options1 = new DeliveryOptions(1000L, 5);
        DeliveryOptions options2 = new DeliveryOptions(1000L, 5);

        if (options1.equals(options2)) {
            assertEquals(options1.hashCode(), options2.hashCode());
        }
    }

    @Test
    void hashCode_sameValues_equalHashCodes() {
        DeliveryOptions options1 = new DeliveryOptions(1000L, 5);
        DeliveryOptions options2 = new DeliveryOptions(1000L, 5);

        assertEquals(options1.hashCode(), options2.hashCode());
    }

    @Test
    void hashCode_differentValues_differentHashCodes() {
        DeliveryOptions options1 = new DeliveryOptions(1000L, 5);
        DeliveryOptions options2 = new DeliveryOptions(2000L, 10);

        assertNotEquals(options1.hashCode(), options2.hashCode());
    }

    @Test
    void toString_containsTimeoutAndPriority() {
        DeliveryOptions options = new DeliveryOptions(5000L, 10);
        String toString = options.toString();

        assertTrue(toString.contains("DeliveryOptions"));
        assertTrue(toString.contains("5000"));
        assertTrue(toString.contains("10"));
    }

    @Test
    void equals_withDefaultValues() {
        DeliveryOptions defaults1 = DeliveryOptions.defaults();
        DeliveryOptions defaults2 = DeliveryOptions.defaults();

        assertEquals(defaults1, defaults2);
        assertEquals(defaults1.hashCode(), defaults2.hashCode());
    }

    @Test
    void constructor_extremeValues() {
        long maxTimeout = Long.MAX_VALUE;
        int maxPriority = Integer.MAX_VALUE;

        DeliveryOptions options = new DeliveryOptions(maxTimeout, maxPriority);

        assertEquals(maxTimeout, options.getTimeoutMillis());
        assertEquals(maxPriority, options.getPriority());
    }
}
