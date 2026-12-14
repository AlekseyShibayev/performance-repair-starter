package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.EntityGraph;
import javax.persistence.Subgraph;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Accessors(chain = true)
public class DynamicEntityGraph {

    private EntityGraphNode root = new EntityGraphNode().setName("root");

    public DynamicEntityGraph with(String... path) {
        if (path == null || path.length < 1) {
            throw new IllegalArgumentException("for entity graph need minimum one parameter");
        }
        for (String name : path) {
            if (StringUtils.isBlank(name)) {
                throw new IllegalArgumentException("entity graph path must not contain blank values");
            }
        }
        EntityGraphNode node = root;
        for (String name : path) {
            node = node.getChildren()
                    .computeIfAbsent(name, key -> new EntityGraphNode().setName(key));
        }
        return this;
    }

    public boolean exist() {
        return !root.getChildren().isEmpty();
    }

    public <E> void prepareGraph(EntityGraph<E> entityGraph) {
        for (EntityGraphNode node : root.getChildren().values()) {
            if (node.getChildren().isEmpty()) {
                entityGraph.addAttributeNodes(node.getName());
            } else {
                fillSubgraph(entityGraph, node);
            }
        }
    }

    @Override
    public String toString() {
        List<String> paths = new ArrayList<>();
        collectPaths(root, "", paths);
        return paths.toString();
    }

    private void collectPaths(EntityGraphNode node, String prefix, List<String> paths) {
        for (EntityGraphNode child : node.getChildren().values()) {
            String path = prefix.isEmpty() ? child.getName() : prefix + "." + child.getName();
            if (child.getChildren().isEmpty()) {
                paths.add(path);
            } else {
                collectPaths(child, path, paths);
            }
        }
    }

    private <E> void fillSubgraph(EntityGraph<E> entityGraph, EntityGraphNode node) {
        Subgraph<E> subgraph = entityGraph.addSubgraph(node.getName());
        for (EntityGraphNode child : node.getChildren().values()) {
            if (child.getChildren().isEmpty()) {
                subgraph.addAttributeNodes(child.getName());
            } else {
                recursionFill(subgraph, child);
            }
        }
    }

    private <E> void recursionFill(Subgraph<E> subgraph, EntityGraphNode node) {
        if (node.getChildren().isEmpty()) {
            subgraph.addAttributeNodes(node.getName());
        } else {
            for (EntityGraphNode child : node.getChildren().values()) {
                recursionFill(subgraph.addSubgraph(node.getName()), child);
            }
        }
    }

}
