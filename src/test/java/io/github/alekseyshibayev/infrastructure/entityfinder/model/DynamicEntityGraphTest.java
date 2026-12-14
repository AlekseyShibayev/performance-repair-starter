package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class DynamicEntityGraphTest {

    @Test
    void test_success_create() {
        DynamicEntityGraph dynamicEntityGraph = new DynamicEntityGraph()
                .with("type")
                .with("status")
                .with("children", "type")
                .with("children", "status");

        Assertions.assertEquals(4, dynamicEntityGraph.getEntityGraphNodes().size());
    }

    @Test
    void to_string_lists_entity_graph_paths() {
        DynamicEntityGraph dynamicEntityGraph = new DynamicEntityGraph()
                .with("type")
                .with("children", "type")
                .with("children", "info");

        Assertions.assertEquals("[type, children.type, children.info]", dynamicEntityGraph.toString());
    }

    @Test
    void test_negative_create() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> new DynamicEntityGraph().with());
    }

    @Test
    void test_negative_create_null_path() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> new DynamicEntityGraph().with((String[]) null));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> new DynamicEntityGraph().with((String) null));
    }

    @Test
    void test_negative_create_blank_path() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> new DynamicEntityGraph().with(""));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> new DynamicEntityGraph().with(" "));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> new DynamicEntityGraph().with("type", null));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> new DynamicEntityGraph().with("type", ""));
    }

    @Test
    void test_create_root_twice_does_not_mutate_nodes() {
        DynamicEntityGraph dynamicEntityGraph = new DynamicEntityGraph()
                .with("1", "1.1")
                .with("1", "1.2")
                .with("2");

        EntityGraphNode firstRoot = dynamicEntityGraph.createTreeAndGetRoot();
        EntityGraphNode secondRoot = dynamicEntityGraph.createTreeAndGetRoot();

        Assertions.assertEquals(2, firstRoot.getNodeList().size());
        Assertions.assertEquals(2, secondRoot.getNodeList().size());

        EntityGraphNode firstOne = firstRoot.getNodeList().get(0);
        EntityGraphNode secondOne = secondRoot.getNodeList().get(0);
        Assertions.assertEquals("1", firstOne.getName());
        Assertions.assertEquals("1", secondOne.getName());
        Assertions.assertEquals(2, firstOne.getNodeList().size());
        Assertions.assertEquals(2, secondOne.getNodeList().size());

        Assertions.assertEquals(3, dynamicEntityGraph.getEntityGraphNodes().size());
        for (EntityGraphNode stored : dynamicEntityGraph.getEntityGraphNodes()) {
            Assertions.assertTrue(stored.getNodeList().isEmpty(),
                    "stored node '" + stored.getName() + "' must not be mutated by tree creation");
        }
    }

    @Test
    void test_create_root_1() {
        DynamicEntityGraph dynamicEntityGraph = new DynamicEntityGraph()
                .with("1", "1.1", "1.1.1", "1.1.1.1")
                .with("1", "1.1", "1.1.1", "1.1.1.2")
                .with("1", "1.1", "1.1.2")
                .with("1", "1.2", "1.2.1")
                .with("1", "1.2", "1.2.2")
                .with("2", "2.1", "2.1.1")
                .with("2", "2.1", "2.1.2")
                .with("2", "2.1", "2.1.3")
                .with("2", "2.2", "2.2.1")
                .with("2", "2.2", "2.2.2");

        EntityGraphNode root = dynamicEntityGraph.createTreeAndGetRoot();

        Assertions.assertEquals("root", root.getName());
        Assertions.assertEquals(2, root.getNodeList().size());

        EntityGraphNode one = root.getNodeList().get(0);
        Assertions.assertEquals("1", one.getName());
        Assertions.assertEquals(2, one.getNodeList().size());

        EntityGraphNode oneOne = one.getNodeList().get(0);
        Assertions.assertEquals("1.1", oneOne.getName());
        Assertions.assertEquals(2, oneOne.getNodeList().size());

        EntityGraphNode oneOneOne = oneOne.getNodeList().get(0);
        Assertions.assertEquals("1.1.1", oneOneOne.getName());
        Assertions.assertEquals(2, oneOneOne.getNodeList().size());
    }

    @Test
    void test_create_root() {
        DynamicEntityGraph dynamicEntityGraph = new DynamicEntityGraph()
                .with("1")
                .with("2")
                .with("3")
                .with("1", "1.1")
                .with("2", "2.1")
                .with("3", "3.1")
                .with("1", "1.1", "1.1.1")
                .with("1", "1.1", "1.1.2")
                .with("1", "1.2", "1.2.1")
                .with("1", "1.2", "1.2.2")
                .with("2", "2.1", "2.1.1")
                .with("2", "2.1", "2.1.2")
                .with("2", "2.1", "2.1.3")
                .with("3", "3.1", "3.1.1");

        EntityGraphNode root = dynamicEntityGraph.createTreeAndGetRoot();
        Assertions.assertEquals("root", root.getName());
        Assertions.assertEquals(3, root.getNodeList().size());

        EntityGraphNode one = root.getNodeList().get(0);
        Assertions.assertEquals("1", one.getName());
        Assertions.assertEquals(2, one.getNodeList().size());
    }

}