package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;

class TimeoutsTest {

    @Test
    void null_means_no_timeout() {
        Assertions.assertNull(Timeouts.validate(null));
    }

    @Test
    void exactly_500_milliseconds_is_valid() {
        Duration timeout = Duration.ofMillis(500);

        Assertions.assertSame(timeout, Timeouts.validate(timeout));
    }

    @Test
    void exactly_max_supported_milliseconds_is_valid() {
        Duration timeout = Duration.ofMillis(2_147_483_000);

        Assertions.assertSame(timeout, Timeouts.validate(timeout));
    }

    @Test
    void zero_and_negative_fail() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> Timeouts.validate(Duration.ZERO));
        Assertions.assertThrows(IllegalArgumentException.class, () -> Timeouts.validate(Duration.ofMillis(-1)));
    }

    @Test
    void shorter_than_500_milliseconds_fails() {
        IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class,
                () -> Timeouts.validate(Duration.ofMillis(499)));

        Assertions.assertEquals(
                "Timeout [PT0.499S] must be at least 500 ms, because Hibernate converts the hint"
                        + " to whole seconds and shorter values disable it."
                        + " Use null when no timeout is needed.",
                exception.getMessage());
    }

    @Test
    void above_max_supported_milliseconds_fails() {
        IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class,
                () -> Timeouts.validate(Duration.ofMillis(2_147_483_001)));

        Assertions.assertEquals(
                "Timeout [PT596H31M23.001S] exceeds the maximum supported [2147483000] ms.",
                exception.getMessage());
    }

    @Test
    void astronomically_large_duration_fails_without_overflow() {
        // Duration#toMillis would throw ArithmeticException on this value
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> Timeouts.validate(Duration.ofSeconds(Long.MAX_VALUE)));
    }
}
