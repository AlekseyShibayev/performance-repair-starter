package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.EntityGraph;
import javax.persistence.Subgraph;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Getter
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

    public <E> void prepareGraph(EntityGraph<E> entityGraph) {
        for (Map.Entry<String, List<List<String>>> entry : groupByFirstSegment(paths).entrySet()) {
            if (entry.getValue().isEmpty()) {
                entityGraph.addAttributeNodes(entry.getKey());
            } else {
                fillSubgraph(entityGraph.addSubgraph(entry.getKey()), entry.getValue());
            }
        }
    }

    @Override
    public String toString() {
        return paths.stream()
                .map(path -> String.join(".", path))
                .toList()
                .toString();
    }

    private <E> void fillSubgraph(Subgraph<E> subgraph, List<List<String>> childPaths) {
        for (Map.Entry<String, List<List<String>>> entry : groupByFirstSegment(childPaths).entrySet()) {
            if (entry.getValue().isEmpty()) {
                subgraph.addAttributeNodes(entry.getKey());
            } else {
                fillSubgraph(subgraph.addSubgraph(entry.getKey()), entry.getValue());
            }
        }
    }

    private static Map<String, List<List<String>>> groupByFirstSegment(List<List<String>> paths) {
        Map<String, List<List<String>>> grouped = new LinkedHashMap<>();
        for (List<String> path : paths) {
            List<List<String>> children = grouped.computeIfAbsent(path.get(0), key -> new ArrayList<>());
            if (path.size() > 1) {
                children.add(path.subList(1, path.size()));
            }
        }
        return grouped;
    }

}
