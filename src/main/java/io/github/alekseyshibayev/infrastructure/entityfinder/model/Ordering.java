package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;


/**
 * When Pageable.Sort not enough - tell how you want sort result set.
 * For example when column for ordering missing in result set.
 * Or when relation one to many and result set have many rows for one result of your original @Entity.
 * <p>
 * Return null, if not need add predicate.
 */
@FunctionalInterface
public interface Ordering<E> extends Specification<E> {

    /**
     * Shortcut for ascending order by root entity property.
     * Use {@link #asc} / {@link #desc} when the sort column belongs to the root entity.
     */
    static <E> Ordering<E> asc(String property) {
        Objects.requireNonNull(property, "Property must not be null");
        return (root, query, cb) -> {
            query.orderBy(cb.asc(root.get(property)));
            return null;
        };
    }

    /**
     * Shortcut for descending order by root entity property.
     */
    static <E> Ordering<E> desc(String property) {
        Objects.requireNonNull(property, "Property must not be null");
        return (root, query, cb) -> {
            query.orderBy(cb.desc(root.get(property)));
            return null;
        };
    }

}
