package io.github.alekseyshibayev.infrastructure.entityfinder;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnSingleCandidate;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.orm.jpa.SharedEntityManagerCreator;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;

/**
 * Registers {@link EntityFinder} only when JPA is really available.
 * <p>
 * JPA is an optional dependency of the starter, so without these conditions the bean is created
 * in applications that have no persistence layer at all and the context fails to start.
 * <p>
 * The condition is checked on {@link EntityManagerFactory}, not on {@link EntityManager}:
 * the shared {@code EntityManager} bean is registered by Spring Data JPA much later than
 * auto-configuration classes are evaluated, so a condition on it would never match.
 */
@AutoConfiguration(after = HibernateJpaAutoConfiguration.class)
@ConditionalOnClass(EntityManager.class)
@ConditionalOnSingleCandidate(EntityManagerFactory.class)
public class EntityFinderAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public EntityFinder entityFinder(ObjectProvider<EntityManager> entityManagerProvider,
                                     EntityManagerFactory entityManagerFactory) {
        EntityManager entityManager = entityManagerProvider.getIfAvailable(
                () -> SharedEntityManagerCreator.createSharedEntityManager(entityManagerFactory));
        return new EntityFinderImpl(entityManager);
    }

}
