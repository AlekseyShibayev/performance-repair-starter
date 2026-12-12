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
     * Time in ms and must be 500 ms or more.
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

}
