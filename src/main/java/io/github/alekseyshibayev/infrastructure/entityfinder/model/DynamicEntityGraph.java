package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import javax.persistence.EntityGraph;
import javax.persistence.Subgraph;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Getter
@Setter
@Accessors(chain = true)
public class DynamicEntityGraph {

    private List<EntityGraphNode> entityGraphNodes = new ArrayList<>();

    public DynamicEntityGraph with(String... path) {
        entityGraphNodes.add(createNode(path));
        return this;
    }

    public boolean exist() {
        return !CollectionUtils.isEmpty(entityGraphNodes);
    }

    public <E> void prepareGraph(EntityGraph<E> entityGraph) {
        EntityGraphNode root = createTreeAndGetRoot();
        fillEntityGraph(entityGraph, root);
    }

    @Override
    public String toString() {
        List<String> paths = new ArrayList<>();
        for (EntityGraphNode node : entityGraphNodes) {
            StringBuilder path = new StringBuilder();
            for (EntityGraphNode current = node; current != null; current = current.getChild()) {
                if (!path.isEmpty()) {
                    path.append('.');
                }
                path.append(current.getName());
            }
            paths.add(path.toString());
        }
        return paths.toString();
    }

    /**
     * private methods
     */
    private EntityGraphNode createNode(String... path) {
        if (path == null || path.length < 1) {
            throw new IllegalArgumentException("for entity graph need minimum one parameter");
        }
        for (String name : path) {
            if (StringUtils.isBlank(name)) {
                throw new IllegalArgumentException("entity graph path must not contain blank values");
            }
        }
        List<EntityGraphNode> tempNodeList = mapToTempNodeList(path);
        bindNodes(tempNodeList);
        return getMainNode(tempNodeList);
    }

    private List<EntityGraphNode> mapToTempNodeList(String[] path) {
        return Arrays.stream(path)
                .map(name -> new EntityGraphNode().setName(name))
                .toList();
    }

    private void bindNodes(List<EntityGraphNode> tempNodeList) {
        for (int i = 1; i < tempNodeList.size(); i++) {
            EntityGraphNode childNode = tempNodeList.get(i);
            EntityGraphNode parentNode = tempNodeList.get(i - 1);
            parentNode.setChild(childNode);
        }
    }

    private EntityGraphNode getMainNode(List<EntityGraphNode> tempNodeList) {
        return tempNodeList.get(0);
    }

    EntityGraphNode createTreeAndGetRoot() {
        EntityGraphNode root = new EntityGraphNode()
                .setName("root");

        for (EntityGraphNode node : entityGraphNodes) {
            recursionCreate(root, node);
        }

        return root;
    }

    private void recursionCreate(EntityGraphNode parent, EntityGraphNode child) {
        EntityGraphNode treeNode = findChild(parent.getNodeList(), child.getName());
        if (treeNode == null) {
            treeNode = new EntityGraphNode().setName(child.getName());
            parent.getNodeList().add(treeNode);
        }
        if (child.getChild() != null) {
            recursionCreate(treeNode, child.getChild());
        }
    }

    private EntityGraphNode findChild(List<EntityGraphNode> parentNodeList, String name) {
        for (EntityGraphNode node : parentNodeList) {
            if (node.getName().equals(name)) {
                return node;
            }
        }
        return null;
    }

    private <E> void fillEntityGraph(EntityGraph<E> entityGraph, EntityGraphNode root) {
        List<EntityGraphNode> rootNodeList = root.getNodeList();
        for (EntityGraphNode node : rootNodeList) {
            if (node.getNodeList().isEmpty()) { // если нет детей
                entityGraph.addAttributeNodes(node.getName());
            } else {
                fillSubgraph(entityGraph, node);
            }
        }
    }

    private <E> void fillSubgraph(EntityGraph<E> entityGraph, EntityGraphNode node) {
        Subgraph<E> subgraph = entityGraph.addSubgraph(node.getName()); // создаешь subgraph seconds
        List<EntityGraphNode> nodeList = node.getNodeList(); // берешь всех детей у seconds
        for (EntityGraphNode child : nodeList) {
            if (child.getNodeList().isEmpty()) { // если у seconds ребёнка нет больше детей
                subgraph.addAttributeNodes(child.getName());
            } else { // дети есть
                recursionFill(subgraph, child);
            }
        }
    }

    private <E> void recursionFill(Subgraph<E> subgraph, EntityGraphNode node) {
        List<EntityGraphNode> nodeList = node.getNodeList();
        if (nodeList.isEmpty()) { // выход из рекурсии
            subgraph.addAttributeNodes(node.getName());
        } else {
            for (EntityGraphNode child : nodeList) {
                recursionFill(subgraph.addSubgraph(node.getName()), child);
            }
        }
    }

}
