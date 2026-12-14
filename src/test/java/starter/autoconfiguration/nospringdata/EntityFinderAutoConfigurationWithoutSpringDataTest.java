package starter.autoconfiguration.nospringdata;

import io.github.alekseyshibayev.infrastructure.entityfinder.EntityFinder;
import io.github.alekseyshibayev.infrastructure.entityfinder.EntityFinderAutoConfiguration;
import io.github.alekseyshibayev.infrastructure.transactioncache.TransactionCache;
import io.github.alekseyshibayev.infrastructure.transactioncache.TransactionCacheAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.data.jpa.repository.JpaRepository;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Consumer with JPA on the classpath, but without Spring Data JPA:
 * {@link EntityFinder} must be skipped instead of failing the context,
 * while {@link TransactionCache} is still registered.
 */
class EntityFinderAutoConfigurationWithoutSpringDataTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(EntityFinderAutoConfiguration.class,
                    TransactionCacheAutoConfiguration.class))
            .withClassLoader(new FilteredClassLoader(JpaRepository.class));

    @Test
    void entity_finder_is_not_registered_without_spring_data_jpa() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).doesNotHaveBean(EntityFinder.class);
            assertThat(context).hasSingleBean(TransactionCache.class);
        });
    }

}
