package starter.autoconfiguration.nopersistence;

import io.github.alekseyshibayev.infrastructure.entityfinder.EntityFinder;
import io.github.alekseyshibayev.infrastructure.transactioncache.TransactionCache;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression for the reported bug: a consumer without persistence must still start,
 * instead of failing with {@code NoClassDefFoundError}/{@code NoSuchBeanDefinitionException}
 * for beans the starter creates unconditionally.
 */
@SpringBootTest(classes = TestApplicationWithoutDataSource.class)
class EntityFinderAutoConfigurationWithoutDataSourceTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void context_starts_without_entity_manager_factory_and_registers_no_entity_finder() {
        assertThat(applicationContext).isNotNull();
        assertThat(applicationContext.getBeanNamesForType(EntityFinder.class)).isEmpty();
        assertThat(applicationContext.getBeanNamesForType(TransactionCache.class)).hasSize(1);
    }

}
