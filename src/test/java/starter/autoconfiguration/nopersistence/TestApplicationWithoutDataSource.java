package starter.autoconfiguration.nopersistence;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * Consumer with JPA and spring-tx on the classpath, but without a data source,
 * so there is no {@code EntityManagerFactory} bean at all.
 */
@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
public class TestApplicationWithoutDataSource {
}
