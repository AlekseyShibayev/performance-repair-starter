package starter.autoconfiguration.jpa;

import io.github.alekseyshibayev.configuration.TestContainers;
import io.github.alekseyshibayev.infrastructure.entityfinder.EntityFinder;
import io.github.alekseyshibayev.infrastructure.entityfinder.model.CommonQuery;
import io.github.alekseyshibayev.infrastructure.transactioncache.TransactionCache;
import io.github.alekseyshibayev.test_domain.entity.FirstInfo;
import io.github.alekseyshibayev.test_domain.repository.FirstInfoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Boots a real Spring Boot context of a consumer that has JPA and spring-tx,
 * but does not scan the starter package. Both beans must come from
 * auto-configuration and must really work.
 */
@SpringBootTest(classes = TestApplication.class, properties = "spring.jpa.hibernate.ddl-auto=create-drop")
class EntityFinderAutoConfigurationTest {

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        var postgres = TestContainers.getPostgresContainer();
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.properties.hibernate.dialect", () -> "org.hibernate.dialect.PostgreSQLDialect");
    }

    @Autowired
    private ApplicationContext applicationContext;
    @Autowired
    private EntityFinder entityFinder;
    @Autowired
    private TransactionCache transactionCache;
    @Autowired
    private FirstInfoRepository firstInfoRepository;
    @Autowired
    private TransactionTemplate transactionTemplate;

    @BeforeEach
    void cleanUp() {
        firstInfoRepository.deleteAllInBatch();
    }

    @Test
    void entity_finder_from_auto_configuration_queries_database() {
        var saved = firstInfoRepository.save(new FirstInfo().setDescription("auto-config"));

        List<FirstInfo> found = entityFinder.findList(new CommonQuery<>(FirstInfo.class));

        assertThat(found).extracting(FirstInfo::getId).containsExactly(saved.getId());
        assertThat(applicationContext.getBeanNamesForType(EntityFinder.class)).hasSize(1);
    }

    @Test
    void transaction_cache_from_auto_configuration_caches_within_transaction() {
        AtomicInteger supplierCalls = new AtomicInteger();

        transactionTemplate.executeWithoutResult(status -> {
            transactionCache.get("it-cache", supplierCalls::incrementAndGet);
            transactionCache.get("it-cache", supplierCalls::incrementAndGet);
        });

        assertThat(supplierCalls).hasValue(1);
        assertThat(applicationContext.getBeanNamesForType(TransactionCache.class)).hasSize(1);
    }

}
