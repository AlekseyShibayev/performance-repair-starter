package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import javax.persistence.EntityGraph;
import javax.persistence.Subgraph;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
    void with_same_path_twice_does_not_duplicate_attributes() {
        DynamicEntityGraph dynamicEntityGraph = new DynamicEntityGraph()
                .with("a", "b")
                .with("a", "c")
                .with("a", "b")
                .with("d");

        @SuppressWarnings("unchecked")
        EntityGraph<Object> entityGraph = mock(EntityGraph.class);
        @SuppressWarnings("unchecked")
        Subgraph<Object> subgraph = mock(Subgraph.class);
        when(entityGraph.addSubgraph("a")).thenReturn(subgraph);

        dynamicEntityGraph.prepareGraph(entityGraph);

        verify(entityGraph).addAttributeNodes("d");
        verify(entityGraph).addSubgraph("a");
        verify(subgraph).addAttributeNodes("b");
        verify(subgraph).addAttributeNodes("c");
    }

    @Test
    void prepare_graph_builds_nested_subgraphs() {
        DynamicEntityGraph dynamicEntityGraph = new DynamicEntityGraph()
                .with("1", "1.1", "1.1.1")
                .with("1", "1.2")
                .with("2");

        @SuppressWarnings("unchecked")
        EntityGraph<Object> entityGraph = mock(EntityGraph.class);
        @SuppressWarnings("unchecked")
        Subgraph<Object> one = mock(Subgraph.class);
        @SuppressWarnings("unchecked")
        Subgraph<Object> oneOne = mock(Subgraph.class);
        when(entityGraph.addSubgraph("1")).thenReturn(one);
        when(one.addSubgraph("1.1")).thenReturn(oneOne);

        dynamicEntityGraph.prepareGraph(entityGraph);

        verify(entityGraph).addAttributeNodes("2");
        verify(entityGraph).addSubgraph("1");
        verify(one).addSubgraph("1.1");
        verify(one).addAttributeNodes("1.2");
        verify(oneOne).addAttributeNodes("1.1.1");
    }

}
