package io.github.alekseyshibayev.infrastructure.entityfinder;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnSingleCandidate;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.JpaRepository;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;

/**
 * Registers {@link EntityFinder} only when JPA and Spring Data JPA are really available.
 * <p>
 * JPA and Spring Data JPA are optional dependencies of the starter, so without these conditions
 * the bean is created in applications that have no persistence layer at all and the context
 * fails to start.
 * <p>
 * The shared {@link EntityManager} bean is registered by Spring Data JPA via a
 * {@code BeanFactoryPostProcessor}, after auto-configuration conditions are evaluated,
 * so the condition is checked on {@link EntityManagerFactory} instead.
 */
@AutoConfiguration(after = HibernateJpaAutoConfiguration.class)
@ConditionalOnClass({EntityManager.class, JpaRepository.class})
@ConditionalOnSingleCandidate(EntityManagerFactory.class)
public class EntityFinderAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public EntityFinder entityFinder(EntityManager entityManager) {
        return new EntityFinderImpl(entityManager);
    }

}
