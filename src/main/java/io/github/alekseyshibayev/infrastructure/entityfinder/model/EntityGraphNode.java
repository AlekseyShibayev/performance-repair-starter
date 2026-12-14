package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.LinkedHashMap;
import java.util.Map;

@Getter
@Setter
@Accessors(chain = true)
public class EntityGraphNode {

    private String name;
    private Map<String, EntityGraphNode> children = new LinkedHashMap<>();

}
