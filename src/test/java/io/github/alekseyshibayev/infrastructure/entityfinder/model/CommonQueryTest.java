package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.Duration;

class CommonQueryTest {

    @Test
    void specification_is_null_by_default() {
        CommonQuery<String> commonQuery = new CommonQuery<>(String.class);

        Assertions.assertNull(commonQuery.getSpecification());
    }

    @Test
    void where_sets_specification() {
        Specification<String> specification = (root, cq, cb) -> cb.conjunction();

        CommonQuery<String> commonQuery = new CommonQuery<>(String.class).where(specification);

        Assertions.assertSame(specification, commonQuery.getSpecification());
    }

    @Test
    void entityGraph_is_null_until_first_with_call() {
        CommonQuery<String> commonQuery = new CommonQuery<>(String.class);

        Assertions.assertNull(commonQuery.getDynamicEntityGraph());
    }

    @Test
    void with_creates_entityGraph_lazily() {
        CommonQuery<String> commonQuery = new CommonQuery<>(String.class).with("type");

        Assertions.assertNotNull(commonQuery.getDynamicEntityGraph());
        Assertions.assertEquals("[type]", commonQuery.getDynamicEntityGraph().toString());
    }

    @Test
    void limit_converts_to_first_page_pageable() {
        CommonQuery<String> commonQuery = new CommonQuery<>(String.class).limit(5);

        Assertions.assertEquals(0, commonQuery.getPageable().getPageNumber());
        Assertions.assertEquals(5, commonQuery.getPageable().getPageSize());
    }

    @Test
    void limit_must_be_greater_than_zero() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> new CommonQuery<>(String.class).limit(0));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> new CommonQuery<>(String.class).limit(-5));
    }

    @Test
    void limit_after_pageable_fails() {
        CommonQuery<String> commonQuery = new CommonQuery<>(String.class)
                .pageable(Pageable.unpaged());

        Assertions.assertThrows(IllegalStateException.class, () -> commonQuery.limit(5));
    }

    @Test
    void pageable_after_limit_fails() {
        CommonQuery<String> commonQuery = new CommonQuery<>(String.class).limit(5);

        Assertions.assertThrows(IllegalStateException.class,
                () -> commonQuery.pageable(Pageable.unpaged()));
    }

    @Test
    void second_limit_fails() {
        CommonQuery<String> commonQuery = new CommonQuery<>(String.class).limit(5);

        Assertions.assertThrows(IllegalStateException.class, () -> commonQuery.limit(3));
    }

    @Test
    void second_pageable_fails() {
        CommonQuery<String> commonQuery = new CommonQuery<>(String.class)
                .pageable(Pageable.unpaged());

        Assertions.assertThrows(IllegalStateException.class,
                () -> commonQuery.pageable(PageRequest.of(0, 5)));
    }

    @Test
    void null_pageable_fails() {
        NullPointerException exception = Assertions.assertThrows(NullPointerException.class,
                () -> new CommonQuery<>(String.class).pageable(null));

        Assertions.assertEquals(
                "Pageable must not be null. Use Pageable.unpaged() instead.", exception.getMessage());
    }

    @Test
    void unpaged_pageable_is_explicit_no_pagination() {
        CommonQuery<String> commonQuery = new CommonQuery<>(String.class)
                .pageable(Pageable.unpaged());

        Assertions.assertFalse(commonQuery.getPageable().isPaged());
    }

    @Test
    void ordering_does_not_conflict_with_limit() {
        CommonQuery<String> commonQuery = new CommonQuery<>(String.class)
                .limit(5)
                .ordering((root, cq, cb) -> {
                    cq.orderBy(cb.asc(root.get("name")));
                    return null;
                });

        Assertions.assertNotNull(commonQuery.getOrdering());
    }

    @Test
    void null_timeout_means_no_timeout() {
        CommonQuery<String> commonQuery = new CommonQuery<>(String.class).timeout(null);

        Assertions.assertNull(commonQuery.getTimeout());
    }

    @Test
    void positive_timeout_is_kept() {
        CommonQuery<String> commonQuery = new CommonQuery<>(String.class).timeout(Duration.ofMillis(500));

        Assertions.assertEquals(Duration.ofMillis(500), commonQuery.getTimeout());
    }

    @Test
    void sub_second_timeout_is_allowed() {
        Duration timeout = Duration.ofMillis(100);

        Assertions.assertSame(timeout, new CommonQuery<>(String.class).timeout(timeout).getTimeout());
    }

    @Test
    void non_positive_timeout_is_rejected() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> new CommonQuery<>(String.class).timeout(Duration.ZERO));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> new CommonQuery<>(String.class).timeout(Duration.ofMillis(-1)));
    }

    @Test
    void sub_millisecond_positive_timeout_is_rejected() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> new CommonQuery<>(String.class).timeout(Duration.ofNanos(999_999)));
    }

    @Test
    void max_timeout_is_allowed() {
        Duration timeout = Duration.ofMillis(Integer.MAX_VALUE);

        Assertions.assertSame(timeout, new CommonQuery<>(String.class).timeout(timeout).getTimeout());
    }

    @Test
    void too_large_timeout_is_rejected() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> new CommonQuery<>(String.class).timeout(Duration.ofMillis(Integer.MAX_VALUE + 1L)));
    }

    @Test
    void to_string_shows_query_shape_without_lambda_references() {
        CommonQuery<String> commonQuery = new CommonQuery<>(String.class)
                .where((root, cq, cb) -> cb.conjunction())
                .pageable(PageRequest.of(0, 10))
                .readOnly()
                .timeout(Duration.ofMillis(500))
                .with("seconds", "secondInfo")
                .with("firstInfo");

        Assertions.assertEquals(
                "CommonQuery(class=String, specification=true, ordering=false,"
                        + " pageable=Page request [number: 0, size 10, sort: UNSORTED],"
                        + " readOnly=true, timeout=PT0.5S,"
                        + " entityGraph=[seconds.secondInfo, firstInfo])",
                commonQuery.toString());
    }
}
