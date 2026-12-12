package io.github.alekseyshibayev.infrastructure.entityfinder;

import io.github.alekseyshibayev.infrastructure.entityfinder.model.CommonQuery;
import io.github.alekseyshibayev.infrastructure.entityfinder.model.CountQuery;
import io.github.alekseyshibayev.infrastructure.entityfinder.model.DynamicEntityGraph;
import io.github.alekseyshibayev.infrastructure.entityfinder.model.Ordering;
import io.github.alekseyshibayev.infrastructure.entityfinder.model.ReturnType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.jpa.QueryHints;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import javax.persistence.EntityGraph;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.Order;
import javax.persistence.criteria.Root;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import static io.github.alekseyshibayev.infrastructure.entityfinder.model.ReturnType.LIST;
import static io.github.alekseyshibayev.infrastructure.entityfinder.model.ReturnType.SLICE;


@Slf4j
@Repository
@RequiredArgsConstructor
public class EntityFinderImpl implements EntityFinder {

    private final EntityManager entityManager;

    public <E> List<E> findList(CommonQuery<E> commonQuery) {
        return findInner(commonQuery, LIST);
    }

    public <E> Slice<E> findSlice(CommonQuery<E> commonQuery) {
        return findSliceInner(commonQuery, root -> root);
    }

    @Override
    public <E, C> List<C> findColumnList(CommonQuery<E> query, String columnName) {
        doColumnNameCheck(columnName);
        var result = findInner(query, LIST, root -> root.get(columnName));
        return (List<C>) result;
    }

    @Override
    public <E, C> Slice<C> findColumnSlice(CommonQuery<E> query, String columnName) {
        doColumnNameCheck(columnName);
        var result = findSliceInner(query, root -> root.get(columnName));
        return (Slice<C>) result;
    }

    private <E> Slice<E> findSliceInner(CommonQuery<E> query,
                                        Function<Root<E>, Expression<?>> selection) {
        doSliceCheck(query);

        List<E> resultList = findInner(query, SLICE, selection);

        Pageable pageable = query.getPageable();
        int pageSize = pageable.getPageSize();
        boolean hasNext = resultList.size() > pageSize;
        return new SliceImpl<>(hasNext ? resultList.subList(0, pageSize) : resultList, pageable, hasNext);
    }

    private void doColumnNameCheck(String columnName) {
        if (StringUtils.isBlank(columnName)) {
            throw new IllegalArgumentException("Column name must be not blank.");
        }
    }

    @Override
    public <E> Long count(CountQuery<E> countQuery) {
        log.debug("try to prepare query from: [{}]", countQuery);

        Class<E> entityClass = countQuery.getClassGenericType();
        Integer limit = countQuery.getLimit();
        validateLimit(limit);
        Specification<E> specification = addNullSafePredicate(countQuery.getSpecification());

        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> criteriaQuery = criteriaBuilder.createQuery(Long.class);
        Root<E> root = criteriaQuery.from(entityClass);

        criteriaQuery.where(specification.toPredicate(root, criteriaQuery, criteriaBuilder));

        /** Remove all Orders the Specifications might have applied */
        List<Order> orderList = criteriaQuery.getOrderList();
        if (!CollectionUtils.isEmpty(orderList)) {
            criteriaQuery.orderBy(Collections.emptyList());
        }

        /** Limit optimization part 1 and distinct */
        boolean distinct = criteriaQuery.isDistinct();
        if (successCaseForLimitOptimization(limit, distinct)) {
            criteriaQuery.select(criteriaBuilder.literal(1L));
        } else {
            if (distinct) {
                criteriaQuery.select(criteriaBuilder.countDistinct(root));
            } else {
                criteriaQuery.select(criteriaBuilder.count(root));
            }
        }

        TypedQuery<Long> typedQuery = entityManager.createQuery(criteriaQuery);

        /** Execution time */
        Duration timeout = countQuery.getTimeout();
        if (timeout != null && !timeout.isZero() && !timeout.isNegative()) {
            typedQuery.setHint(QueryHints.SPEC_HINT_TIMEOUT, (int) timeout.toMillis());
        }

        /** Limit optimization part 2 */
        if (successCaseForLimitOptimization(limit, distinct)) {
            typedQuery.setMaxResults(limit);
        }

        List<Long> resultList = typedQuery.getResultList();
        return CollectionUtils.isEmpty(resultList) ? 0 : resultList.stream()
                .mapToLong(Long::longValue)
                .sum();
    }

    private void validateLimit(Integer limit) {
        if (limit != null && limit <= 0) {
            throw new IllegalArgumentException("Limit must be greater than zero.");
        }
    }

    private boolean successCaseForLimitOptimization(Integer limit, boolean distinct) {
        return limit != null && limit > 0 && !distinct;
    }

    private <E> void doSliceCheck(CommonQuery<E> commonQuery) {
        Pageable pageable = commonQuery.getPageable();
        if (pageable == null || !pageable.isPaged()) {
            throw new IllegalArgumentException("pageable must be paged");
        }
    }

    private <E> List<E> findInner(CommonQuery<E> commonQuery, ReturnType returnType) {
        return findInner(commonQuery, returnType, root -> root);
    }

    private <E> List<E> findInner(CommonQuery<E> commonQuery, ReturnType returnType,
                                  Function<Root<E>, Expression<?>> selection) {
        log.debug("try to prepare query from: [{}]", commonQuery);

        Class<E> entityClass = commonQuery.getClassGenericType();
        Pageable pageable = commonQuery.getPageable();
        DynamicEntityGraph dynamicEntityGraph = commonQuery.getDynamicEntityGraph();

        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<E> criteriaQuery = criteriaBuilder.createQuery(entityClass);
        Root<E> root = criteriaQuery.from(entityClass);

        Specification<E> specification = addNullSafePredicate(commonQuery.getSpecification());

        Ordering<E> ordering = commonQuery.getOrdering();
        Sort sort = pageable != null ? pageable.getSort() : Sort.unsorted();
        if (ordering != null) {
            specification = specification.and(ordering);
        } else if (sort.isSorted()) {
            List<Order> orders = QueryUtils.toOrders(sort, root, criteriaBuilder);
            criteriaQuery.orderBy(orders);
        }

        criteriaQuery.select(asExpression(selection.apply(root)))
                .where(specification.toPredicate(root, criteriaQuery, criteriaBuilder));

        TypedQuery<E> typedQuery = entityManager.createQuery(criteriaQuery);

        if (dynamicEntityGraph != null && dynamicEntityGraph.exist()) {
            EntityGraph<E> entityGraph = entityManager.createEntityGraph(entityClass);
            dynamicEntityGraph.prepareGraph(entityGraph);
            typedQuery.setHint(QueryHints.HINT_LOADGRAPH, entityGraph);
        }

        if (pageable != null && pageable.isPaged()) {
            switch (returnType) {
                case SLICE -> setSlicePagination(typedQuery, pageable);
                case LIST -> setListPagination(typedQuery, pageable);
                default -> throw new UnsupportedOperationException("[%s] not supported yet".formatted(returnType));
            }
        }

        if (commonQuery.isReadOnly()) {
            typedQuery.setHint(QueryHints.HINT_READONLY, true);
        }

        Duration timeout = commonQuery.getTimeout();
        if (timeout != null && !timeout.isZero() && !timeout.isNegative()) {
            typedQuery.setHint(QueryHints.SPEC_HINT_TIMEOUT, (int) timeout.toMillis());
        }

        return typedQuery.getResultList();
    }

    @SuppressWarnings("unchecked")
    private <E> Expression<E> asExpression(Expression<?> expression) {
        return (Expression<E>) expression;
    }

    private int resolveOffset(Pageable pageable) {
        long offset = pageable.getOffset();
        if (offset > Integer.MAX_VALUE) {
            throw new IllegalArgumentException(
                    "Page offset [%d] is too large, maximum supported is [%d]. Use keyset pagination for deep pages."
                            .formatted(offset, Integer.MAX_VALUE));
        }
        return (int) offset;
    }

    private <E> void setSlicePagination(TypedQuery<E> typedQuery, Pageable pageable) {
        int pageSize = pageable.getPageSize();
        if (pageSize >= Integer.MAX_VALUE - 1) {
            throw new IllegalArgumentException(
                    "Page size [%d] is too large for slice, maximum supported is [%d]. Use keyset pagination for deep pages."
                            .formatted(pageSize, Integer.MAX_VALUE - 2));
        }
        setOffsetAndLimit(typedQuery, resolveOffset(pageable), pageSize + 1);
    }

    private <E> void setListPagination(TypedQuery<E> typedQuery, Pageable pageable) {
        setOffsetAndLimit(typedQuery, resolveOffset(pageable), pageable.getPageSize());
    }

    private <E> void setOffsetAndLimit(TypedQuery<E> typedQuery, int offset, int maxResults) {
        if (offset > 0) {
            typedQuery.setFirstResult(offset);
        }
        typedQuery.setMaxResults(maxResults);
    }

    private <E> Specification<E> addNullSafePredicate(Specification<E> specification) {
        Specification<E> nullSafePredicate = (root, query, criteriaBuilder) -> criteriaBuilder.equal(criteriaBuilder.literal(2), 2);
        return nullSafePredicate.and(specification);
    }

}