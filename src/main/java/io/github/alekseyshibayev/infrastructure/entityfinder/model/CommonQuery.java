package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

@Getter
@Accessors(chain = true)
@ToString
@RequiredArgsConstructor
public class CommonQuery<E> {

    private final Class<E> classGenericType;
    private Specification<E> specification;

    /**
     * If ordering != null pageable.sort will be ignored.
     */
    private Ordering<E> ordering;
    private Pageable pageable;

    private boolean readOnly;
    private Integer maximumExecutionTime; // Time in ms and must be 500 ms or more
    /**
     * Created lazily on first {@link #with(String...)} call, null when no entity graph is requested.
     */
    private DynamicEntityGraph dynamicEntityGraph;


    public CommonQuery<E> specification(Specification<E> specification) {
        this.specification = specification;
        return this;
    }

    public CommonQuery<E> ordering(Ordering<E> ordering) {
        this.ordering = ordering;
        return this;
    }

    public CommonQuery<E> pageable(Pageable pageable) {
        this.pageable = pageable;
        return this;
    }

    public CommonQuery<E> maximumExecutionTime(Integer maximumExecutionTime) {
        this.maximumExecutionTime = maximumExecutionTime;
        return this;
    }

    /**
     * This method need for modify CommonQuery by parameters for entity graph.
     * Entity graph need for eager loading fields for entity <E>.
     * This method takes graph branches as field names.
     * <p>
     *        E
     *      / |
     *     A  B
     *   / |
     *  C  D
     * <p>
     * For load E with A, C, B use:
     * .with(A, C)
     * .with(B)
     */
    public CommonQuery<E> with(String... path) {
        if (dynamicEntityGraph == null) {
            dynamicEntityGraph = new DynamicEntityGraph();
        }
        dynamicEntityGraph.with(path);
        return this;
    }

    public boolean hasDynamicEntityGraph() {
        return dynamicEntityGraph != null && dynamicEntityGraph.exist();
    }

    /**
     * Encapsulate boilerplate.
     */
    public CommonQuery<E> readOnly() {
        this.readOnly = true;
        return this;
    }

}
