package io.github.alekseyshibayev.infrastructure.entityfinder;

import io.github.alekseyshibayev.infrastructure.entityfinder.model.CommonQuery;
import io.github.alekseyshibayev.infrastructure.entityfinder.model.CountQuery;
import org.hibernate.jpa.QueryHints;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;

/**
 * The validated timeout must reach the query hint in milliseconds, unchanged.
 */
class EntityFinderTimeoutTest {

    private EntityManager entityManager;
    private TypedQuery<Object> typedQuery;
    private EntityFinderImpl entityFinder;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        entityManager = mock(EntityManager.class);
        CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class, withSettings().defaultAnswer(RETURNS_DEEP_STUBS));
        CriteriaQuery<Object> criteriaQuery = mock(CriteriaQuery.class, withSettings().defaultAnswer(RETURNS_DEEP_STUBS));
        typedQuery = mock(TypedQuery.class);

        when(entityManager.getCriteriaBuilder()).thenReturn(criteriaBuilder);
        when(criteriaBuilder.createQuery(any(Class.class))).thenReturn(criteriaQuery);
        when(entityManager.createQuery(criteriaQuery)).thenReturn(typedQuery);
        when(typedQuery.getResultList()).thenReturn(List.of());

        entityFinder = new EntityFinderImpl(entityManager);
    }

    @Test
    void findList_passes_timeout_to_hint_in_milliseconds() {
        entityFinder.findList(new CommonQuery<>(Object.class).timeout(Duration.ofMillis(500)));

        assertThat(timeoutHint()).isEqualTo(500);
    }

    @Test
    void findList_passes_max_supported_timeout_to_hint() {
        entityFinder.findList(new CommonQuery<>(Object.class)
                .timeout(Duration.ofMillis(2_147_483_000)));

        assertThat(timeoutHint()).isEqualTo(2_147_483_000);
    }

    @Test
    void count_passes_timeout_to_hint_in_milliseconds() {
        entityFinder.count(new CountQuery<>(Object.class).timeout(Duration.ofMillis(500)));

        assertThat(timeoutHint()).isEqualTo(500);
    }

    @Test
    void count_passes_max_supported_timeout_to_hint() {
        entityFinder.count(new CountQuery<>(Object.class)
                .timeout(Duration.ofMillis(2_147_483_000)));

        assertThat(timeoutHint()).isEqualTo(2_147_483_000);
    }

    @Test
    void timeout_hint_is_not_set_when_timeout_is_null() {
        entityFinder.findList(new CommonQuery<>(Object.class));

        verify(typedQuery, never()).setHint(eq(QueryHints.SPEC_HINT_TIMEOUT), any());
    }

    @Test
    void count_timeout_hint_is_not_set_when_timeout_is_null() {
        entityFinder.count(new CountQuery<>(Object.class));

        verify(typedQuery, never()).setHint(eq(QueryHints.SPEC_HINT_TIMEOUT), any());
    }

    private int timeoutHint() {
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(typedQuery).setHint(eq(QueryHints.SPEC_HINT_TIMEOUT), captor.capture());
        return (int) captor.getValue();
    }
}
