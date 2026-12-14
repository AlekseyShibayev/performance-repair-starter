package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.EntityGraph;
import javax.persistence.Subgraph;
import java.util.ArrayList;
import java.util.LinkedHashMap;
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
        return !paths.isEmpty();
    }

    public <E> void prepareGraph(EntityGraph<E> entityGraph) {
        for (Map.Entry<String, List<List<String>>> entry : groupPaths(paths).entrySet()) {
            List<List<String>> tails = nonEmptyTails(entry.getValue());
            if (tails.isEmpty()) {
                entityGraph.addAttributeNodes(entry.getKey());
            } else {
                fillSubgraph(entityGraph.addSubgraph(entry.getKey()), tails);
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

    private <E> void fillSubgraph(Subgraph<E> subgraph, List<List<String>> pathTails) {
        for (Map.Entry<String, List<List<String>>> entry : groupPaths(pathTails).entrySet()) {
            List<List<String>> tails = nonEmptyTails(entry.getValue());
            if (tails.isEmpty()) {
                subgraph.addAttributeNodes(entry.getKey());
            } else {
                fillSubgraph(subgraph.addSubgraph(entry.getKey()), tails);
            }
        }
    }

    private static Map<String, List<List<String>>> groupPaths(List<List<String>> paths) {
        Map<String, List<List<String>>> grouped = new LinkedHashMap<>();
        for (List<String> path : paths) {
            if (path.isEmpty()) {
                continue;
            }
            String name = path.get(0);
            List<String> tail = path.size() == 1 ? List.of() : path.subList(1, path.size());
            grouped.computeIfAbsent(name, key -> new ArrayList<>()).add(tail);
        }
        return grouped;
    }

    private static List<List<String>> nonEmptyTails(List<List<String>> tails) {
        List<List<String>> result = new ArrayList<>();
        for (List<String> tail : tails) {
            if (!tail.isEmpty()) {
                result.add(tail);
            }
        }
        return result;
    }

}
