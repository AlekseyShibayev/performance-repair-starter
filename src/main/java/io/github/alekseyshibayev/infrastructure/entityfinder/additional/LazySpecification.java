package io.github.alekseyshibayev.infrastructure.entityfinder.additional;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.function.Supplier;

/**
 * Need for two-phase preparation of specifications.
 * Specification is prepared during the toPredicate() phase.
 * Return null predicate if supplier is null or return null specification.
 * <p>
 * Criteria api example:
 *         CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
 *         CriteriaQuery<E> criteriaQuery = criteriaBuilder.createQuery(entityClass);
 *         Root<E> root = criteriaQuery.from(entityClass);
 *         ...
 *         criteriaQuery.select(root)
 *                 .where(specification.toPredicate(root, criteriaQuery, criteriaBuilder)); // this is prepare predicate phase
 */
@RequiredArgsConstructor
public class LazySpecification<E> implements Specification<E> {

    private final Supplier<Specification<E>> howToGetSpecification;

    @Override
    public Predicate toPredicate(Root<E> root, CriteriaQuery<?> cq, CriteriaBuilder cb) {
        return howToGetSpecification == null ? null : getPredicateOrNull(root, cq, cb);
    }

    private Predicate getPredicateOrNull(Root<E> root, CriteriaQuery<?> cq, CriteriaBuilder cb) {
        Specification<E> specification = howToGetSpecification.get();
        return specification == null ? null : specification.toPredicate(root, cq, cb);
    }

}
