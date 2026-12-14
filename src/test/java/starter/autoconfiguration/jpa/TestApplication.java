package starter.autoconfiguration.jpa;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Application root of a "consumer" outside {@code io.github.alekseyshibayev}:
 * it does not component-scan the starter package, so all starter beans come
 * from auto-configuration only.
 */
@SpringBootApplication
@EntityScan("io.github.alekseyshibayev.test_domain.entity")
@EnableJpaRepositories("io.github.alekseyshibayev.test_domain.repository")
public class TestApplication {
}
