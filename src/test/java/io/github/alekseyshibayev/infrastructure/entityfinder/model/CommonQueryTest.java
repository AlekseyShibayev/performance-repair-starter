package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

class CommonQueryTest {

    @Test
    void entityGraph_is_null_until_first_with_call() {
        CommonQuery<String> commonQuery = new CommonQuery<>(String.class);

        Assertions.assertNull(commonQuery.getDynamicEntityGraph());
    }

    @Test
    void with_creates_entityGraph_lazily() {
        CommonQuery<String> commonQuery = new CommonQuery<>(String.class).with("type");

        Assertions.assertNotNull(commonQuery.getDynamicEntityGraph());
        Assertions.assertTrue(commonQuery.getDynamicEntityGraph().exist());
        Assertions.assertEquals(1, commonQuery.getDynamicEntityGraph().getEntityGraphNodes().size());
    }

    @Test
    void limit_converts_to_first_page_pageable() {
        CommonQuery<String> commonQuery = new CommonQuery<>(String.class).limit(5);

        Assertions.assertEquals(0, commonQuery.getPageable().getPageNumber());
        Assertions.assertEquals(5, commonQuery.getPageable().getPageSize());
    }

    @Test
    void limit_keeps_previously_set_sort() {
        CommonQuery<String> commonQuery = new CommonQuery<>(String.class)
                .sort(Sort.by("name").descending())
                .limit(5);

        Assertions.assertEquals(Sort.by("name").descending(), commonQuery.getPageable().getSort());
    }

    @Test
    void sort_rebuilds_paged_pageable() {
        CommonQuery<String> commonQuery = new CommonQuery<>(String.class)
                .pageable(PageRequest.of(1, 5))
                .sort(Sort.by("name"));

        Assertions.assertEquals(1, commonQuery.getPageable().getPageNumber());
        Assertions.assertEquals(5, commonQuery.getPageable().getPageSize());
        Assertions.assertEquals(Sort.by("name"), commonQuery.getPageable().getSort());
    }

    @Test
    void pageable_replaces_previous_sort() {
        CommonQuery<String> commonQuery = new CommonQuery<>(String.class)
                .sort(Sort.by("name"))
                .pageable(PageRequest.of(0, 5, Sort.by("id")));

        Assertions.assertNull(commonQuery.getSort());
        Assertions.assertEquals(Sort.by("id"), commonQuery.getPageable().getSort());
    }

    @Test
    void limit_must_be_greater_than_zero() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> new CommonQuery<>(String.class).limit(0));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> new CommonQuery<>(String.class).limit(-5));
    }

    @Test
    void pageable_replaces_previous_limit() {
        CommonQuery<String> commonQuery = new CommonQuery<>(String.class)
                .limit(5)
                .pageable(Pageable.unpaged());

        Assertions.assertFalse(commonQuery.getPageable().isPaged());
    }
}
