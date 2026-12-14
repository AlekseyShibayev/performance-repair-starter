package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;

class CountQueryTest {

    @Test
    void positive_timeout_is_kept() {
        CountQuery<String> countQuery = new CountQuery<>(String.class).timeout(Duration.ofMillis(500));

        Assertions.assertEquals(Duration.ofMillis(500), countQuery.getTimeout());
    }
}
