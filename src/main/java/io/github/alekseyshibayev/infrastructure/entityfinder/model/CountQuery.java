package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import java.time.Duration;

@Getter
@RequiredArgsConstructor
public class CountQuery<E> {

    private final Class<E> classGenericType;
    private Specification<E> specification;

    /**
     * Query execution timeout. Minimum is 500 ms, {@code null} means no timeout.
     */
    private Duration timeout;

    /**
     * Need for limit optimization.
     * Do not work with distinct.
     * sql example: select 1 from X where Y limit Z
     */
    private Integer limit;

    /**
     * Predicate for the WHERE clause. Applied on top of the null safe predicate.
     */
    public CountQuery<E> where(Specification<E> specification) {
        this.specification = specification;
        return this;
    }

    public CountQuery<E> timeout(Duration timeout) {
        this.timeout = timeout;
        return this;
    }

    public CountQuery<E> limit(Integer limit) {
        this.limit = limit;
        return this;
    }

    @Override
    public String toString() {
        return "CountQuery("
                + "class=" + (classGenericType == null ? null : classGenericType.getSimpleName())
                + ", specification=" + (specification != null)
                + ", timeout=" + timeout
                + ", limit=" + limit
                + ")";
    }

}
