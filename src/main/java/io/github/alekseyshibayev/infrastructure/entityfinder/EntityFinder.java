package io.github.alekseyshibayev.infrastructure.entityfinder;

import io.github.alekseyshibayev.infrastructure.entityfinder.model.CommonQuery;
import io.github.alekseyshibayev.infrastructure.entityfinder.model.CountQuery;
import org.springframework.data.domain.Slice;

import java.util.List;

/**
 * This class have methods for select any @Entity.
 * Superstructure over Criteria API and Spring Data.
 */
public interface EntityFinder {

    /**
     * Base method, analog of Spring Data findAll(), but expanding it.
     * support:
     * 1. entityGraph: v2 experimental, any @Entity, infinity depth
     * 2. specification: if specification exist - then add null safe predicate 2=2
     * 3. pageable: if pageable exist - then add sorting and pagination logic (offset + pageSize, without count(*))
     * 4. readOnly: if readOnly true - add readOnly as hint
     * 5. timeout: if timeout is set (500..2147483000 ms, validated) - add timeout hint in milliseconds
     */
    <E> List<E> findList(CommonQuery<E> commonQuery);

    /**
     * When you want pagination without int total, use Slice instead of Page, because Slice work without additional count(*) select.
     * support:
     * 1. entityGraph: v2 experimental, any @Entity, infinity depth
     * 2. specification: if specification exist - then add null safe predicate 2=2
     * 3. pageable: if pageable exist - then add sorting and pagination logic
     * 4. readOnly: if readOnly true - add readOnly as hint
     * 5. timeout: if timeout is set (500..2147483000 ms, validated) - add timeout hint in milliseconds
     */
    <E> Slice<E> findSlice(CommonQuery<E> commonQuery);

    /**
     * Use when you want to find only one column, for example id or name from root entity.
     */
    <E, C> List<C> findColumnList(CommonQuery<E> query, String columnName);

    <E, C> Slice<C> findColumnSlice(CommonQuery<E> query, String columnName);

    /**
     * Common method for sql count(*), with criteria API.
     * support:
     * 1. specification: if specification exist - then add null safe predicate 2=2
     * 2. timeout: if timeout is set (500..2147483000 ms, validated) - add timeout hint in milliseconds
     * 3. limit optimization: sql example: select 1 from X where Y limit Z
     * WARNING: if you use joins and result set contains more than one row for one entity:
     * - specification must contain criteriaQuery.distinct(true)
     * - limit optimization will not work with distinct
     */
    <E> Long count(CountQuery<E> commonQuery);

}