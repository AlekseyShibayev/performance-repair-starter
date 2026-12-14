package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import java.time.Duration;

final class Timeouts {

    private static final Duration MIN_TIMEOUT = Duration.ofMillis(500);
    private static final Duration MAX_TIMEOUT = Duration.ofMillis(Integer.MAX_VALUE / 1000 * 1000);

    private Timeouts() {
    }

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
