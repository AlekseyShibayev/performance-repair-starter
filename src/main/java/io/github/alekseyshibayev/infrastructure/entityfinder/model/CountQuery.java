package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.springframework.data.jpa.domain.Specification;

@Getter
@Accessors(chain = true)
@ToString
@RequiredArgsConstructor
public class CountQuery<E> {

    private final Class<E> classGenericType;
    private Specification<E> specification;

    /**
     * Time in ms and must be 500 ms or more.
     */
    private Integer maximumExecutionTime;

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

    public CountQuery<E> maximumExecutionTime(Integer maximumExecutionTime) {
        this.maximumExecutionTime = maximumExecutionTime;
        return this;
    }

    public CountQuery<E> limit(Integer limit) {
        this.limit = limit;
        return this;
    }

}
