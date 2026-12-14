package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.Duration;
import java.util.Objects;

@Getter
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
    /**
     * Query execution timeout: a positive duration of 1 ms to {@code Integer.MAX_VALUE} ms,
     * or {@code null} for no timeout. Actual precision and rounding are provider-specific.
     */
    private Duration timeout;
    /**
     * Created lazily on first {@link #with(String...)} call, null when no entity graph is requested.
     */
    private DynamicEntityGraph dynamicEntityGraph;


    /**
     * Predicate for the WHERE clause. Applied on top of the null safe predicate.
     */
    public CommonQuery<E> where(Specification<E> specification) {
        this.specification = specification;
        return this;
    }

    public CommonQuery<E> ordering(Ordering<E> ordering) {
        this.ordering = ordering;
        return this;
    }

    /**
     * REST path: use pageable provided by the controller.
     * Mutually exclusive with {@link #limit(int)}.
     */
    public CommonQuery<E> pageable(Pageable pageable) {
        Objects.requireNonNull(pageable, "Pageable must not be null. Use Pageable.unpaged() instead.");
        if (this.pageable != null) {
            throw new IllegalStateException("Pageable or limit is already set. Use only one of them.");
        }
        this.pageable = pageable;
        return this;
    }

    /**
     * Client code path: shortcut for {@code pageable(PageRequest.of(0, limit))}.
     * Sort is set by {@link #ordering(Ordering)}.
     * Mutually exclusive with {@link #pageable(Pageable)}.
     */
    public CommonQuery<E> limit(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be greater than zero.");
        }
        if (this.pageable != null) {
            throw new IllegalStateException("Pageable or limit is already set. Use only one of them.");
        }
        this.pageable = PageRequest.of(0, limit);
        return this;
    }

    /**
     * @param timeout positive duration of 1 ms to {@code Integer.MAX_VALUE} ms, or {@code null} for no timeout
     * @throws IllegalArgumentException for non-positive values, values shorter than 1 ms or too large values
     */
    public CommonQuery<E> timeout(Duration timeout) {
        this.timeout = Timeouts.validate(timeout);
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

    @Override
    public String toString() {
        return "CommonQuery("
                + "class=" + (classGenericType == null ? null : classGenericType.getSimpleName())
                + ", specification=" + (specification != null)
                + ", ordering=" + (ordering != null)
                + ", pageable=" + pageable
                + ", readOnly=" + readOnly
                + ", timeout=" + timeout
                + ", entityGraph=" + (dynamicEntityGraph == null ? "[]" : dynamicEntityGraph)
                + ")";
    }

}
