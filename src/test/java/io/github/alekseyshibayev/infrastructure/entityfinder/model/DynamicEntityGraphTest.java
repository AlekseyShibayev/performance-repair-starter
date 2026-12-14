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

        Assertions.assertEquals("[type, status, children.type, children.status]",
                dynamicEntityGraph.toString());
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
    void with_same_path_twice_does_not_duplicate_nodes() {
        DynamicEntityGraph dynamicEntityGraph = new DynamicEntityGraph()
                .with("a", "b")
                .with("a", "c")
                .with("a", "b")
                .with("d");

        Assertions.assertEquals(2, dynamicEntityGraph.getRoot().getChildren().size());

        EntityGraphNode a = dynamicEntityGraph.getRoot().getChildren().get("a");
        Assertions.assertEquals(2, a.getChildren().size());
        Assertions.assertEquals("[a.b, a.c, d]", dynamicEntityGraph.toString());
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

        EntityGraphNode root = dynamicEntityGraph.getRoot();

        Assertions.assertEquals("root", root.getName());
        Assertions.assertEquals(2, root.getChildren().size());

        EntityGraphNode one = root.getChildren().get("1");
        Assertions.assertEquals("1", one.getName());
        Assertions.assertEquals(2, one.getChildren().size());

        EntityGraphNode oneOne = one.getChildren().get("1.1");
        Assertions.assertEquals("1.1", oneOne.getName());
        Assertions.assertEquals(2, oneOne.getChildren().size());

        EntityGraphNode oneOneOne = oneOne.getChildren().get("1.1.1");
        Assertions.assertEquals("1.1.1", oneOneOne.getName());
        Assertions.assertEquals(2, oneOneOne.getChildren().size());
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

        EntityGraphNode root = dynamicEntityGraph.getRoot();
        Assertions.assertEquals("root", root.getName());
        Assertions.assertEquals(3, root.getChildren().size());

        EntityGraphNode one = root.getChildren().get("1");
        Assertions.assertEquals("1", one.getName());
        Assertions.assertEquals(2, one.getChildren().size());
    }

}
