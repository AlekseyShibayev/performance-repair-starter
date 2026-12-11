package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import io.github.alekseyshibayev.configuration.SpringBootTest;
import io.github.alekseyshibayev.infrastructure.entityfinder.additional.LazySpecification;
import io.github.alekseyshibayev.test_domain.entity.FirstInfo;
import io.github.alekseyshibayev.test_domain.entity.FirstInfo_;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

class LazySpecificationTest extends SpringBootTest {

    @DisplayName("""
            Null LazySpecification should replicate the behavior of the null Specification.
            """)
    @Test
    void test_1() {
        firstInfoRepository.deleteAllInBatch();

        List<FirstInfo> firstInfos = firstInfoRepository.saveAll(List.of(
                new FirstInfo().setDescription("A"),
                new FirstInfo().setDescription("B"),
                new FirstInfo().setDescription("C")
        ));

        Assertions.assertThat(findWithNullSupplier()).hasSize(3);
        Assertions.assertThat(findWithNullSpecification()).hasSize(3);
        Assertions.assertThat(findWithNullPredicate()).hasSize(3);
        Assertions.assertThat(findWithDescriptionAndNullSpecification("A")).hasSize(1);
        Assertions.assertThat(findWithDescriptionOrNullSpecification("A")).hasSize(1);

        firstInfoRepository.deleteAllById(firstInfos.stream().map(FirstInfo::getId).toList());
    }

    private List<FirstInfo> findWithNullSupplier() {
        var query = new CommonQuery<>(FirstInfo.class)
                .setSpecification(new LazySpecification<>(null));
        return entityFinder.findAllAsList(query);
    }

    private List<FirstInfo> findWithNullSpecification() {
        var query = new CommonQuery<>(FirstInfo.class)
                .setSpecification(new LazySpecification<>(() -> null));
        return entityFinder.findAllAsList(query);
    }

    private List<FirstInfo> findWithNullPredicate() {
        var query = new CommonQuery<>(FirstInfo.class)
                .setSpecification(new LazySpecification<>(this::nullPredicate));
        return entityFinder.findAllAsList(query);
    }

    private List<FirstInfo> findWithDescriptionAndNullSpecification(String description) {
        var query = new CommonQuery<>(FirstInfo.class)
                .setSpecification(descriptionIs(description)
                        .and(new LazySpecification<>(() -> null)));
        return entityFinder.findAllAsList(query);
    }

    private List<FirstInfo> findWithDescriptionOrNullSpecification(String description) {
        var query = new CommonQuery<>(FirstInfo.class)
                .setSpecification(descriptionIs(description)
                        .or(new LazySpecification<>(() -> null)));
        return entityFinder.findAllAsList(query);
    }

    private Specification<FirstInfo> descriptionIs(String description) {
        return (root, cq, cb) -> cb.equal(root.get(FirstInfo_.DESCRIPTION), description);
    }

    private Specification<FirstInfo> nullPredicate() {
        return (root, cq, cb) -> null;
    }

}
