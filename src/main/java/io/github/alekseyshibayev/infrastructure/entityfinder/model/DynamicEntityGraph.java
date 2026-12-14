package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import org.apache.commons.lang3.StringUtils;

import javax.persistence.EntityGraph;
import javax.persistence.Subgraph;
import java.util.ArrayList;
import java.util.List;

public class DynamicEntityGraph {

    private final List<List<String>> paths = new ArrayList<>();

    public DynamicEntityGraph with(String... path) {
        if (path == null || path.length == 0) {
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

    public <E> void prepareGraph(EntityGraph<E> entityGraph) {
        for (List<String> path : paths) {
            addPath(entityGraph, path);
        }
    }

    @Override
    public String toString() {
        return paths.stream()
                .map(path -> String.join(".", path))
                .toList()
                .toString();
    }

    private <E> void addPath(EntityGraph<E> entityGraph, List<String> path) {
        if (path.size() == 1) {
            entityGraph.addAttributeNodes(path.get(0));
        } else {
            addPath(entityGraph.addSubgraph(path.get(0)), path.subList(1, path.size()));
        }
    }

    private <E> void addPath(Subgraph<E> subgraph, List<String> path) {
        if (path.size() == 1) {
            subgraph.addAttributeNodes(path.get(0));
        } else {
            addPath(subgraph.addSubgraph(path.get(0)), path.subList(1, path.size()));
        }
    }

}
