package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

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
}
