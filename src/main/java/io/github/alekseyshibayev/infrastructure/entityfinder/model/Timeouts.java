package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import java.time.Duration;

/**
 * Provider-independent timeout contract shared by {@link CommonQuery} and {@link CountQuery}.
 */
final class Timeouts {

    private static final Duration MINIMUM = Duration.ofMillis(1);
    private static final Duration MAXIMUM = Duration.ofMillis(Integer.MAX_VALUE);

    private Timeouts() {
    }

    /**
     * Null means no timeout. Any other value must be between 1 ms and {@code Integer.MAX_VALUE} ms.
     */
    static Duration validate(Duration timeout) {
        if (timeout == null) {
            return null;
        }
        if (timeout.compareTo(MINIMUM) < 0 || timeout.compareTo(MAXIMUM) > 0) {
            throw new IllegalArgumentException(
                    "Timeout [" + timeout + "] must be between 1 and " + Integer.MAX_VALUE + " ms."
                            + " Use null when no timeout is needed.");
        }
        return timeout;
    }

}
