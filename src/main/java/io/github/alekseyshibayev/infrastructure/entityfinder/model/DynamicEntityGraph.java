package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import javax.persistence.EntityGraph;
import javax.persistence.Subgraph;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@Accessors(chain = true)
public class DynamicEntityGraph {

    private List<List<String>> paths = new ArrayList<>();

    public DynamicEntityGraph with(String... path) {
        if (path == null || path.length < 1) {
            throw new IllegalArgumentException("for entity graph need minimum one parameter");
        }
        for (String name : path) {
            if (StringUtils.isBlank(name)) {
                throw new IllegalArgumentException("entity graph path must not contain blank values");
            }
        }
        paths.add(List.of(path));
        return this;
    }

    public boolean exist() {
        return !CollectionUtils.isEmpty(paths);
    }

    public <E> void prepareGraph(EntityGraph<E> entityGraph) {
        EntityGraphNode root = createTreeAndGetRoot();
        fillEntityGraph(entityGraph, root);
    }

    @Override
    public String toString() {
        return paths.stream()
                .map(path -> String.join(".", path))
                .toList()
                .toString();
    }

    EntityGraphNode createTreeAndGetRoot() {
        EntityGraphNode root = new EntityGraphNode()
                .setName("root");
        Map<EntityGraphNode, Map<String, EntityGraphNode>> childrenByName = new IdentityHashMap<>();

        for (List<String> path : paths) {
            addPath(root, path, childrenByName);
        }

        return root;
    }

    private void addPath(EntityGraphNode root, List<String> path,
                         Map<EntityGraphNode, Map<String, EntityGraphNode>> childrenByName) {
        EntityGraphNode parent = root;
        for (String name : path) {
            Map<String, EntityGraphNode> children = childrenByName.computeIfAbsent(parent, node -> new HashMap<>());
            EntityGraphNode child = children.get(name);
            if (child == null) {
                child = new EntityGraphNode().setName(name);
                children.put(name, child);
                parent.getNodeList().add(child);
            }
            parent = child;
        }
    }

    private <E> void fillEntityGraph(EntityGraph<E> entityGraph, EntityGraphNode root) {
        List<EntityGraphNode> rootNodeList = root.getNodeList();
        for (EntityGraphNode node : rootNodeList) {
            if (node.getNodeList().isEmpty()) {
                entityGraph.addAttributeNodes(node.getName());
            } else {
                fillSubgraph(entityGraph, node);
            }
        }
    }

    private <E> void fillSubgraph(EntityGraph<E> entityGraph, EntityGraphNode node) {
        Subgraph<E> subgraph = entityGraph.addSubgraph(node.getName());
        List<EntityGraphNode> nodeList = node.getNodeList();
        for (EntityGraphNode child : nodeList) {
            if (child.getNodeList().isEmpty()) {
                subgraph.addAttributeNodes(child.getName());
            } else {
                recursionFill(subgraph, child);
            }
        }
    }

    private <E> void recursionFill(Subgraph<E> subgraph, EntityGraphNode node) {
        List<EntityGraphNode> nodeList = node.getNodeList();
        if (nodeList.isEmpty()) {
            subgraph.addAttributeNodes(node.getName());
        } else {
            for (EntityGraphNode child : nodeList) {
                recursionFill(subgraph.addSubgraph(node.getName()), child);
            }
        }
    }

}
