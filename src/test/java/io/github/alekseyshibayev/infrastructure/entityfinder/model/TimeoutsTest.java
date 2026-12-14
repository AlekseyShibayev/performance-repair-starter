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
    void positive_timeout_is_returned_unchanged() {
        Duration oneMillis = Duration.ofMillis(1);
        Duration subSecond = Duration.ofMillis(100);
        Duration max = Duration.ofMillis(Integer.MAX_VALUE);

        Assertions.assertSame(oneMillis, Timeouts.validate(oneMillis));
        Assertions.assertSame(subSecond, Timeouts.validate(subSecond));
        Assertions.assertSame(max, Timeouts.validate(max));
    }

    @Test
    void zero_and_negative_fail() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> Timeouts.validate(Duration.ZERO));
        Assertions.assertThrows(IllegalArgumentException.class, () -> Timeouts.validate(Duration.ofMillis(-1)));
        Assertions.assertThrows(IllegalArgumentException.class, () -> Timeouts.validate(Duration.ofSeconds(-1)));
    }

    @Test
    void positive_sub_millisecond_timeout_fails() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> Timeouts.validate(Duration.ofNanos(999_999)));
    }

    @Test
    void too_large_timeout_fails() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> Timeouts.validate(Duration.ofMillis(Integer.MAX_VALUE + 1L)));
    }

    @Test
    void astronomically_large_duration_fails_without_overflow() {
        // Duration#toMillis would throw ArithmeticException on this value
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> Timeouts.validate(Duration.ofSeconds(Long.MAX_VALUE)));
    }

}
