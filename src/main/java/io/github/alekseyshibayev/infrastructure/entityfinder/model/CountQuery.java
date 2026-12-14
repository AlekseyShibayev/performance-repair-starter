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
     * Query execution timeout: a positive duration of 1 ms to {@code Integer.MAX_VALUE} ms,
     * or {@code null} for no timeout. Actual precision and rounding are provider-specific.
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

    /**
     * @param timeout positive duration of 1 ms to {@code Integer.MAX_VALUE} ms, or {@code null} for no timeout
     * @throws IllegalArgumentException for non-positive values, values shorter than 1 ms or too large values
     */
    public CountQuery<E> timeout(Duration timeout) {
        this.timeout = Timeouts.validate(timeout);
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
