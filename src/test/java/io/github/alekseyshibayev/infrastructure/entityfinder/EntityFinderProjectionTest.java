package io.github.alekseyshibayev.infrastructure.entityfinder;

import io.github.alekseyshibayev.configuration.SpringBootTest;
import io.github.alekseyshibayev.infrastructure.entityfinder.model.CommonQuery;
import io.github.alekseyshibayev.test_domain.entity.FirstInfo;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

class EntityFinderProjectionTest extends SpringBootTest {

    @Test
    void should_return_only_one_column() {
        var resultList = firstInfoRepository.saveAll(List.of(
                new FirstInfo().setDescription("A"),
                new FirstInfo().setDescription("B"),
                new FirstInfo().setDescription("C")
        ));

        var idsQuery = new CommonQuery<>(FirstInfo.class);
        List<Long> ids = entityFinder.findOneColumnAsList(idsQuery, "id");

        Assertions.assertThat(ids.get(0).getClass()).isEqualTo(Long.class);
        Assertions.assertThat(ids).containsExactlyInAnyOrderElementsOf(
                resultList.stream().map(FirstInfo::getId).toList());

        var namesQuery = new CommonQuery<>(FirstInfo.class);
        List<String> names = entityFinder.findOneColumnAsList(namesQuery, "description");

        Assertions.assertThat(names.get(0).getClass()).isEqualTo(String.class);
        Assertions.assertThat(names).containsExactlyInAnyOrderElementsOf(
                resultList.stream().map(FirstInfo::getDescription).toList());

        var filteredQuery = new CommonQuery<>(FirstInfo.class)
                .setSpecification(descriptionIs("A"));
        List<String> filteredNames = entityFinder.findOneColumnAsList(filteredQuery, "description");

        Assertions.assertThat(filteredNames).hasSize(1);
        Assertions.assertThat(filteredNames).containsSequence("A");
    }

    @Test
    void findOneColumnAsList_does_not_mutate_query_test() {
        var resultList = firstInfoRepository.saveAll(List.of(
                new FirstInfo().setDescription("A"),
                new FirstInfo().setDescription("B"),
                new FirstInfo().setDescription("C")
        ));

        var query = new CommonQuery<>(FirstInfo.class);

        List<Long> ids = entityFinder.findOneColumnAsList(query, "id");
        List<String> names = entityFinder.findOneColumnAsList(query, "description");

        Assertions.assertThat(ids).containsExactlyInAnyOrderElementsOf(
                resultList.stream().map(FirstInfo::getId).toList());
        Assertions.assertThat(names).containsExactlyInAnyOrder("A", "B", "C");

        List<FirstInfo> entities = entityFinder.findAllAsList(query);

        Assertions.assertThat(entities)
                .hasSize(3)
                .extracting(FirstInfo::getDescription)
                .containsExactlyInAnyOrder("A", "B", "C");
    }

    @Test
    void findOneColumnAsSlice_does_not_mutate_query_test() {
        firstInfoRepository.saveAll(List.of(
                new FirstInfo().setDescription("A"),
                new FirstInfo().setDescription("B"),
                new FirstInfo().setDescription("C")
        ));

        var query = new CommonQuery<>(FirstInfo.class)
                .setPageable(PageRequest.of(0, 2, Sort.by("description")));

        Slice<Long> ids = entityFinder.findOneColumnAsSlice(query, "id");
        Assertions.assertThat(ids.getContent()).hasSize(2);

        Slice<FirstInfo> entities = entityFinder.findAllAsSlice(query);

        Assertions.assertThat(entities.getContent())
                .extracting(FirstInfo::getDescription)
                .containsExactly("A", "B");
    }

    @Test
    void blank_column_name_test() {
        Assertions.assertThatThrownBy(
                        () -> entityFinder.findOneColumnAsList(new CommonQuery<>(FirstInfo.class), " "))
                .isInstanceOf(InvalidDataAccessApiUsageException.class)
                .hasRootCauseInstanceOf(IllegalArgumentException.class)
                .hasRootCauseMessage("Column name must be not blank.");

        Assertions.assertThatThrownBy(
                        () -> entityFinder.findOneColumnAsSlice(
                                new CommonQuery<>(FirstInfo.class), null))
                .isInstanceOf(InvalidDataAccessApiUsageException.class)
                .hasRootCauseInstanceOf(IllegalArgumentException.class)
                .hasRootCauseMessage("Column name must be not blank.");
    }

    @Test
    void findOneColumnAsSlice_test() {
        var resultList = firstInfoRepository.saveAll(List.of(
                new FirstInfo().setDescription("A"),
                new FirstInfo().setDescription("B"),
                new FirstInfo().setDescription("C")
        ));

        Map<Long, FirstInfo> infoById = resultList.stream()
                .collect(Collectors.toMap(FirstInfo::getId, Function.identity()));

        var firstPageQuery = new CommonQuery<>(FirstInfo.class)
                .setPageable(PageRequest.of(0, 1, Sort.by("description")));
        Slice<Long> firstSlice = entityFinder.findOneColumnAsSlice(firstPageQuery, "id");
        Assertions.assertThat(firstSlice.hasNext()).isTrue();
        List<Long> firstIds = firstSlice.getContent();
        Assertions.assertThat(firstIds.get(0).getClass()).isEqualTo(Long.class);
        Assertions.assertThat(infoById.get(firstIds.get(0)).getDescription()).isEqualTo("A");

        var lastPageQuery = new CommonQuery<>(FirstInfo.class)
                .setPageable(PageRequest.of(1, 2, Sort.by("description")));
        Slice<Long> lastSlice = entityFinder.findOneColumnAsSlice(lastPageQuery, "id");
        Assertions.assertThat(lastSlice.hasNext()).isFalse();
        List<Long> lastIds = lastSlice.getContent();
        Assertions.assertThat(infoById.get(lastIds.get(0)).getDescription()).isEqualTo("C");

        var emptyPageQuery = new CommonQuery<>(FirstInfo.class)
                .setPageable(PageRequest.of(2, 2, Sort.by("description")));
        Slice<Long> emptySlice = entityFinder.findOneColumnAsSlice(emptyPageQuery, "id");
        Assertions.assertThat(emptySlice.hasNext()).isFalse();
        Assertions.assertThat(emptySlice.getContent()).isEmpty();
    }

    private org.springframework.data.jpa.domain.Specification<FirstInfo> descriptionIs(String description) {
        return (root, cq, cb) -> cb.equal(root.get("description"), description);
    }

}
