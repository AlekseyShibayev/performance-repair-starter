package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.springframework.data.jpa.domain.Specification;

import java.time.Duration;

@Getter
@ToString
@RequiredArgsConstructor
public class CountQuery<E> {

    private final Class<E> classGenericType;
    private Specification<E> specification;

    /**
     * Must be in [500, 2147483000] ms, or null when no timeout is needed.
     */
    private Duration timeout;

    /**
     * Need for limit optimization.
     * Do not work with distinct.
     * sql example: select 1 from X where Y limit Z
     */
    private Integer limit;

    public CountQuery<E> specification(Specification<E> specification) {
        this.specification = specification;
        return this;
    }

    /**
     * @param timeout duration in [500, 2147483000] ms, or null for no timeout
     * @throws IllegalArgumentException for non-null values outside the supported range
     */
    public CountQuery<E> timeout(Duration timeout) {
        this.timeout = Timeouts.validate(timeout);
        return this;
    }

    public CountQuery<E> limit(Integer limit) {
        this.limit = limit;
        return this;
    }

}
