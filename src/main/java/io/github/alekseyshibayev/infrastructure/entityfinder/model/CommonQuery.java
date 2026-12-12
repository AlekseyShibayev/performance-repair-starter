package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.time.Duration;

@Getter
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
    private Duration timeout;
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

    /**
     * Shortcut for {@code pageable(PageRequest.of(0, limit, currentSort))}.
     * Sort of the already set pageable is preserved.
     * A later {@link #pageable(Pageable)} call replaces the limit (and vice versa).
     * Use {@link #ordering(Ordering)} when sort column is not in the root entity.
     */
    public CommonQuery<E> limit(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be greater than zero.");
        }
        Sort currentSort = pageable != null ? pageable.getSort() : Sort.unsorted();
        this.pageable = PageRequest.of(0, limit, currentSort);
        return this;
    }

    public CommonQuery<E> timeout(Duration timeout) {
        this.timeout = timeout;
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

    /**
     * Encapsulate boilerplate.
     */
    public CommonQuery<E> readOnly() {
        this.readOnly = true;
        return this;
    }

}
