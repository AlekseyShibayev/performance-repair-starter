package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import java.time.Duration;

/**
 * Single place for the timeout contract shared by {@link CommonQuery} and {@link CountQuery}.
 */
final class Timeouts {

    /**
     * Hibernate converts the millisecond hint to whole seconds with rounding, so anything
     * below 500 ms becomes 0 seconds and disables the timeout. See
     * org.hibernate.query.internal.AbstractProducedQuery#setHint.
     */
    private static final Duration MIN_TIMEOUT = Duration.ofMillis(500);
    /**
     * Hibernate keeps the timeout as int seconds and multiplies it back by 1000 when hints are
     * collected, so larger millisecond values overflow. See AbstractProducedQuery#collectHints.
     */
    private static final Duration MAX_TIMEOUT = Duration.ofMillis(Integer.MAX_VALUE / 1000 * 1000);

    private Timeouts() {
    }

    /**
     * Returns the timeout unchanged when it can be passed to the JPA hint, otherwise fails fast.
     * {@code null} means "no timeout". Zero, negative and shorter than 500 ms values are rejected
     * instead of silently disabling the timeout, and values above the supported maximum are
     * rejected instead of overflowing. Values are compared as {@link Duration}s, so no
     * intermediate millisecond value can overflow.
     */
    static Duration validate(Duration timeout) {
        if (timeout == null) {
            return null;
        }
        if (timeout.compareTo(MIN_TIMEOUT) < 0) {
            throw new IllegalArgumentException(
                    ("Timeout [%s] must be at least 500 ms, because Hibernate converts the hint"
                            + " to whole seconds and shorter values disable it."
                            + " Use null when no timeout is needed.").formatted(timeout));
        }
        if (timeout.compareTo(MAX_TIMEOUT) > 0) {
            throw new IllegalArgumentException(
                    "Timeout [%s] exceeds the maximum supported [%d] ms."
                            .formatted(timeout, Integer.MAX_VALUE / 1000 * 1000));
        }
        return timeout;
    }
}
