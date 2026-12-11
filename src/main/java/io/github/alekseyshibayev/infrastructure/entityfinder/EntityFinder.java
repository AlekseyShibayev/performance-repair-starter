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
     * 3. pageable: if pageable exist - then add sorting and pagination logic, pagination as limit only
     * 4. readOnly: if readOnly true - add readOnly as hint
     * 5. timeout: if maximumExecutionTime > 0 - add timeout hint. Time in ms and must be 500 ms or more
     */
    <E> List<E> findAllAsList(CommonQuery<E> commonQuery);

    /**
     * When you want pagination without int total, use Slice instead of Page, because Slice work without additional count(*) select.
     * support:
     * 1. entityGraph: v2 experimental, any @Entity, infinity depth
     * 2. specification: if specification exist - then add null safe predicate 2=2
     * 3. pageable: if pageable exist - then add sorting and pagination logic
     * 4. readOnly: if readOnly true - add readOnly as hint
     * 5. timeout: if maximumExecutionTime > 0 - add timeout hint. Time in ms and must be 500 ms or more
     */
    <E> Slice<E> findAllAsSlice(CommonQuery<E> commonQuery);

    /**
     * Use when you want to find only one column, for example id or name from root entity.
     */
    <E, C> List<C> findOneColumnAsList(CommonQuery<E> query, String columnName);

    <E, C> Slice<C> findOneColumnAsSlice(CommonQuery<E> query, String columnName);

    /**
     * Common method for sql count(*), with criteria API.
     * support:
     * 1. specification: if specification exist - then add null safe predicate 2=2
     * 2. timeout: if maximumExecutionTime > 0 - add timeout hint. Time in ms and must be 500 ms or more
     * 3. limit optimization: sql example: select 1 from X where Y limit Z
     * WARNING: if you use joins and result set contains more than one row for one entity:
     * - specification must contain criteriaQuery.distinct(true)
     * - limit optimization will not work with distinct
     */
    <E> Long count(CountQuery<E> commonQuery);

    /**
     * Use this method if part of entities loaded before and contains in first level cache.
     * Hibernate execute IN query only with absent entities.
     * Return naked Entity, need load LAZY fields additionally.
     */
    <E> List<E> findByIds(List<Long> ids, Class<E> entityClass);

}