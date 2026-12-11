package io.github.alekseyshibayev.infrastructure.entityfinder;

import io.github.alekseyshibayev.configuration.SpringBootTest;
import io.github.alekseyshibayev.infrastructure.entityfinder.model.CountQuery;
import io.github.alekseyshibayev.test_domain.entity.First;
import io.github.alekseyshibayev.test_domain.entity.FirstInfo;
import io.github.alekseyshibayev.test_domain.entity.Second;
import io.github.alekseyshibayev.test_domain.entity.SecondInfo;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

class EntityFinderCountTest extends SpringBootTest {

    @Test
    void count_test() {
        var resultList = firstInfoRepository.saveAll(List.of(
                new FirstInfo().setDescription("A"),
                new FirstInfo().setDescription("B"),
                new FirstInfo().setDescription("C")
        ));

        Assertions.assertThat(entityFinder.count(new CountQuery<>(FirstInfo.class)))
                .isEqualTo(3);

        Assertions.assertThat(entityFinder.count(
                        new CountQuery<>(FirstInfo.class)
                                .setSpecification(descriptionIs("A")))
                )
                .isEqualTo(1);

        Assertions.assertThat(entityFinder.count(
                        new CountQuery<>(FirstInfo.class)
                                .setSpecification(descriptionIs("D")))
                )
                .isEqualTo(0);
    }

    @Test
    void count_with_limit_test() {
        var resultList = firstInfoRepository.saveAll(List.of(
                new FirstInfo().setDescription("A"),
                new FirstInfo().setDescription("B"),
                new FirstInfo().setDescription("C")
        ));

        Assertions.assertThat(entityFinder.count(
                        new CountQuery<>(FirstInfo.class)
                                .setLimit(2))
                )
                .isEqualTo(2);

        Assertions.assertThat(entityFinder.count(
                        new CountQuery<>(FirstInfo.class)
                                .setLimit(10))
                )
                .isEqualTo(3);

        Assertions.assertThat(entityFinder.count(
                        new CountQuery<>(FirstInfo.class)
                                .setSpecification(descriptionIs("D"))
                                .setLimit(10))
                )
                .isEqualTo(0);
    }

    @Test
    void count_with_non_positive_limit_test() {
        firstInfoRepository.saveAll(List.of(
                new FirstInfo().setDescription("A"),
                new FirstInfo().setDescription("B"),
                new FirstInfo().setDescription("C")
        ));

        Assertions.assertThatThrownBy(() -> entityFinder.count(
                        new CountQuery<>(FirstInfo.class)
                                .setLimit(0))
                )
                .hasRootCauseInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Limit must be greater than zero.");

        Assertions.assertThatThrownBy(() -> entityFinder.count(
                        new CountQuery<>(FirstInfo.class)
                                .setLimit(-5))
                )
                .hasRootCauseInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Limit must be greater than zero.");
    }

    @Test
    void count_with_timeout_test() {
        firstInfoRepository.saveAll(List.of(
                new FirstInfo().setDescription("A"),
                new FirstInfo().setDescription("B"),
                new FirstInfo().setDescription("C")
        ));

        Assertions.assertThat(entityFinder.count(
                        new CountQuery<>(FirstInfo.class)
                                .setMaximumExecutionTime(500))
                )
                .isEqualTo(3);
    }

    @Test
    void count_with_distinct_test() {
        prepareTestData();

        Assertions.assertThat(entityFinder.count(
                        new CountQuery<>(First.class)
                                .setSpecification((root, cq, cb) -> {
                                    cq.distinct(true);
                                    root.join("seconds");
                                    return null;
                                })
                ))
                .isEqualTo(3);

        Assertions.assertThat(entityFinder.count(
                        new CountQuery<>(First.class)
                                .setSpecification((root, cq, cb) -> {
                                    cq.distinct(true);
                                    root.join("seconds");
                                    return null;
                                })
                                .setLimit(2) // limit optimisation will not work
                ))
                .isEqualTo(3);

        Assertions.assertThat(entityFinder.count(
                        new CountQuery<>(First.class)
                                .setSpecification((root, cq, cb) -> {
                                    cq.distinct(true);
                                    root.join("seconds");
                                    return null;
                                })
                                .setLimit(10) // limit optimisation will not work
                ))
                .isEqualTo(3);
    }

    private void prepareTestData() {
        List.of("A", "B", "C").forEach(name -> {
            var first = new First().setFirstInfo(new FirstInfo().setDescription(name));
            var second = new Second()
                    .setFirst(first)
                    .setSecondInfo(new SecondInfo().setDescription(name));
            first.getSeconds().add(second);
            firstRepository.save(first);
        });
    }

    private org.springframework.data.jpa.domain.Specification<FirstInfo> descriptionIs(String description) {
        return (root, cq, cb) -> cb.equal(root.get("description"), description);
    }

}
