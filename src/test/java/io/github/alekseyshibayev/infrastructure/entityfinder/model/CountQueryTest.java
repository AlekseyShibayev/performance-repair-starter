package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.time.Duration;

class CountQueryTest {

    @Test
    void specification_is_null_by_default() {
        CountQuery<String> countQuery = new CountQuery<>(String.class);

        Assertions.assertNull(countQuery.getSpecification());
    }

    @Test
    void where_sets_specification() {
        Specification<String> specification = (root, cq, cb) -> cb.conjunction();

        CountQuery<String> countQuery = new CountQuery<>(String.class).where(specification);

        Assertions.assertSame(specification, countQuery.getSpecification());
    }

    @Test
    void timeout_and_limit_are_set() {
        Duration timeout = Duration.ofMillis(500);

        CountQuery<String> countQuery = new CountQuery<>(String.class)
                .timeout(timeout)
                .limit(5);

        Assertions.assertEquals(timeout, countQuery.getTimeout());
        Assertions.assertEquals(5, countQuery.getLimit());
    }

    @Test
    void to_string_shows_query_shape_without_lambda_references() {
        CountQuery<String> countQuery = new CountQuery<>(String.class)
                .where((root, cq, cb) -> cb.conjunction())
                .timeout(Duration.ofMillis(500))
                .limit(5);

        Assertions.assertEquals(
                "CountQuery(class=String, specification=true, timeout=PT0.5S, limit=5)",
                countQuery.toString());
    }
}
