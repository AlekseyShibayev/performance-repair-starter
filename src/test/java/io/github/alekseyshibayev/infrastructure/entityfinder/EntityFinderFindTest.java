package io.github.alekseyshibayev.infrastructure.entityfinder;

import io.github.alekseyshibayev.configuration.SpringBootTest;
import io.github.alekseyshibayev.infrastructure.entityfinder.model.CommonQuery;
import io.github.alekseyshibayev.test_domain.entity.First;
import io.github.alekseyshibayev.test_domain.entity.FirstInfo;
import io.github.alekseyshibayev.test_domain.entity.Second;
import io.github.alekseyshibayev.test_domain.entity.SecondInfo;
import org.assertj.core.api.Assertions;
import org.hibernate.Session;
import org.junit.jupiter.api.Test;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.time.Duration;
import java.util.List;

class EntityFinderFindTest extends SpringBootTest {

    @Test
    void findList_test() {
        saveThreeInfos();

        List<FirstInfo> result = entityFinder.findList(new CommonQuery<>(FirstInfo.class));

        Assertions.assertThat(result)
                .hasSize(3)
                .extracting(FirstInfo::getDescription)
                .containsExactlyInAnyOrder("A", "B", "C");
    }

    @Test
    void findList_with_specification_test() {
        saveThreeInfos();

        List<FirstInfo> result = entityFinder.findList(
                new CommonQuery<>(FirstInfo.class)
                        .specification(descriptionIs("B")));

        Assertions.assertThat(result)
                .hasSize(1)
                .extracting(FirstInfo::getDescription)
                .containsExactly("B");
    }

    @Test
    void findList_with_pageable_test() {
        saveThreeInfos();

        List<FirstInfo> firstPage = entityFinder.findList(
                new CommonQuery<>(FirstInfo.class)
                        .pageable(PageRequest.of(0, 2, Sort.by("description"))));

        Assertions.assertThat(firstPage)
                .hasSize(2)
                .extracting(FirstInfo::getDescription)
                .containsExactly("A", "B");

        // for list pageable works as offset + limit
        List<FirstInfo> secondPage = entityFinder.findList(
                new CommonQuery<>(FirstInfo.class)
                        .pageable(PageRequest.of(1, 2, Sort.by("description"))));

        Assertions.assertThat(secondPage)
                .hasSize(1)
                .extracting(FirstInfo::getDescription)
                .containsExactly("C");
    }

    @Test
    void findList_with_limit_and_ordering_test() {
        saveThreeInfos();

        List<FirstInfo> result = entityFinder.findList(
                new CommonQuery<>(FirstInfo.class)
                        .limit(2)
                        .ordering((root, cq, cb) -> {
                            cq.orderBy(cb.desc(root.get("description")));
                            return null;
                        }));

        Assertions.assertThat(result)
                .hasSize(2)
                .extracting(FirstInfo::getDescription)
                .containsExactly("C", "B");
    }

    @Test
    void findList_with_limit_test() {
        saveThreeInfos();

        List<FirstInfo> result = entityFinder.findList(
                new CommonQuery<>(FirstInfo.class)
                        .limit(2)
                        .ordering((root, cq, cb) -> {
                            cq.orderBy(cb.asc(root.get("description")));
                            return null;
                        }));

        Assertions.assertThat(result)
                .hasSize(2)
                .extracting(FirstInfo::getDescription)
                .containsExactly("A", "B");
    }

    @Test
    void findList_with_unpaged_pageable_test() {
        saveThreeInfos();

        List<FirstInfo> result = entityFinder.findList(
                new CommonQuery<>(FirstInfo.class)
                        .pageable(Pageable.unpaged()));

        Assertions.assertThat(result)
                .hasSize(3)
                .extracting(FirstInfo::getDescription)
                .containsExactlyInAnyOrder("A", "B", "C");
    }

    @Test
    void findList_with_ordering_test() {
        saveThreeInfos();

        List<FirstInfo> result = entityFinder.findList(
                new CommonQuery<>(FirstInfo.class)
                        // must be ignored, because ordering is set
                        .pageable(PageRequest.of(0, 10, Sort.by("description").ascending()))
                        .ordering((root, cq, cb) -> {
                            cq.orderBy(cb.desc(root.get("description")));
                            return null;
                        }));

        Assertions.assertThat(result)
                .extracting(FirstInfo::getDescription)
                .containsExactly("C", "B", "A");
    }

    @Test
    void findList_read_only_test() {
        saveThreeInfos();

        transactionTemplate.executeWithoutResult(transactionStatus -> {
            List<FirstInfo> result = entityFinder.findList(
                    new CommonQuery<>(FirstInfo.class).readOnly());

            Session session = entityManager.unwrap(Session.class);
            Assertions.assertThat(result)
                    .hasSize(3)
                    .allSatisfy(firstInfo -> Assertions.assertThat(session.isReadOnly(firstInfo)).isTrue());
        });
    }

    @Test
    void findList_with_timeout_test() {
        saveThreeInfos();

        List<FirstInfo> result = entityFinder.findList(
                new CommonQuery<>(FirstInfo.class)
                        .timeout(Duration.ofMillis(500)));

        Assertions.assertThat(result).hasSize(3);
    }

    @Test
    void findList_with_entity_graph_test() {
        var first = new First().setFirstInfo(new FirstInfo().setDescription("A"));
        var second = new Second()
                .setFirst(first)
                .setSecondInfo(new SecondInfo().setDescription("A"));
        first.getSeconds().add(second);
        firstRepository.saveAndFlush(first);

        List<First> result = entityFinder.findList(
                new CommonQuery<>(First.class)
                        .with("seconds", "secondInfo"));

        Assertions.assertThat(result).hasSize(1);
        Assertions.assertThat(result.get(0).getSeconds()).hasSize(1);
        Assertions.assertThat(result.get(0).getSeconds().get(0).getSecondInfo().getDescription())
                .isEqualTo("A");
    }

    @Test
    void findSlice_test() {
        saveThreeInfos();

        Slice<FirstInfo> firstSlice = entityFinder.findSlice(
                new CommonQuery<>(FirstInfo.class)
                        .pageable(PageRequest.of(0, 2, Sort.by("description"))));

        Assertions.assertThat(firstSlice.getNumber()).isZero();
        Assertions.assertThat(firstSlice.getSize()).isEqualTo(2);
        Assertions.assertThat(firstSlice.hasNext()).isTrue();
        Assertions.assertThat(firstSlice.getContent())
                .extracting(FirstInfo::getDescription)
                .containsExactly("A", "B");

        Slice<FirstInfo> lastSlice = entityFinder.findSlice(
                new CommonQuery<>(FirstInfo.class)
                        .pageable(PageRequest.of(1, 2, Sort.by("description"))));

        Assertions.assertThat(lastSlice.getNumber()).isEqualTo(1);
        Assertions.assertThat(lastSlice.hasNext()).isFalse();
        Assertions.assertThat(lastSlice.getContent())
                .extracting(FirstInfo::getDescription)
                .containsExactly("C");

        Slice<FirstInfo> emptySlice = entityFinder.findSlice(
                new CommonQuery<>(FirstInfo.class)
                        .pageable(PageRequest.of(2, 2, Sort.by("description"))));

        Assertions.assertThat(emptySlice.hasNext()).isFalse();
        Assertions.assertThat(emptySlice.getContent()).isEmpty();
    }

    @Test
    void findSlice_with_unpaged_pageable_test() {
        Assertions.assertThatThrownBy(
                        () -> entityFinder.findSlice(
                                new CommonQuery<>(FirstInfo.class)
                                        .pageable(Pageable.unpaged())))
                .isInstanceOf(InvalidDataAccessApiUsageException.class)
                .hasRootCauseInstanceOf(IllegalArgumentException.class)
                .hasRootCauseMessage("pageable must be paged");
    }

    @Test
    void findSlice_with_specification_test() {
        saveThreeInfos();

        Slice<FirstInfo> result = entityFinder.findSlice(
                new CommonQuery<>(FirstInfo.class)
                        .specification(descriptionIs("B"))
                        .pageable(PageRequest.of(0, 2)));

        Assertions.assertThat(result.hasNext()).isFalse();
        Assertions.assertThat(result.getContent())
                .extracting(FirstInfo::getDescription)
                .containsExactly("B");
    }

    @Test
    void findSlice_with_desc_sort_test() {
        saveThreeInfos();

        Slice<FirstInfo> result = entityFinder.findSlice(
                new CommonQuery<>(FirstInfo.class)
                        .pageable(PageRequest.of(0, 2, Sort.by("description").descending())));

        Assertions.assertThat(result.hasNext()).isTrue();
        Assertions.assertThat(result.getContent())
                .extracting(FirstInfo::getDescription)
                .containsExactly("C", "B");
    }

    @Test
    void findSlice_without_pageable_test() {
        Assertions.assertThatThrownBy(
                        () -> entityFinder.findSlice(new CommonQuery<>(FirstInfo.class)))
                .isInstanceOf(InvalidDataAccessApiUsageException.class)
                .hasRootCauseInstanceOf(IllegalArgumentException.class)
                .hasRootCauseMessage("pageable must be paged");
    }

    @Test
    void findList_uses_pageable_offset_instead_of_page_number_times_page_size() {
        saveThreeInfos();

        // pageNumber * pageSize would be 4 and return nothing, getOffset must win
        Pageable customPageable = new PageRequest(2, 2, Sort.by("description")) {
            @Override
            public long getOffset() {
                return 1;
            }
        };

        List<FirstInfo> result = entityFinder.findList(
                new CommonQuery<>(FirstInfo.class)
                        .pageable(customPageable));

        Assertions.assertThat(result)
                .extracting(FirstInfo::getDescription)
                .containsExactly("B", "C");
    }

    @Test
    void findList_with_too_large_offset_fails_with_clear_message() {
        saveThreeInfos();

        Assertions.assertThatThrownBy(() -> entityFinder.findList(
                        new CommonQuery<>(FirstInfo.class)
                                .pageable(PageRequest.of(2, Integer.MAX_VALUE))))
                .hasRootCauseInstanceOf(IllegalArgumentException.class)
                .hasRootCauseMessage("Page offset [4294967294] is too large, maximum supported is [2147483647]."
                        + " Use keyset pagination for deep pages.");
    }

    @Test
    void findList_accepts_any_positive_page_size() {
        saveThreeInfos();

        List<FirstInfo> result = entityFinder.findList(
                new CommonQuery<>(FirstInfo.class)
                        .pageable(PageRequest.of(0, Integer.MAX_VALUE - 1)));

        Assertions.assertThat(result).hasSize(3);
    }

    @Test
    void findSlice_with_too_large_page_size_fails_with_clear_message() {
        saveThreeInfos();

        Assertions.assertThatThrownBy(() -> entityFinder.findSlice(
                        new CommonQuery<>(FirstInfo.class)
                                .pageable(PageRequest.of(0, Integer.MAX_VALUE))))
                .hasRootCauseInstanceOf(IllegalArgumentException.class)
                .hasRootCauseMessage("Page size [2147483647] is too large for slice, maximum supported is [2147483646]."
                        + " Use keyset pagination for deep pages.");
    }

    @Test
    void findSlice_accepts_max_supported_page_size() {
        saveThreeInfos();

        Slice<FirstInfo> result = entityFinder.findSlice(
                new CommonQuery<>(FirstInfo.class)
                        .pageable(PageRequest.of(0, Integer.MAX_VALUE - 1)));

        Assertions.assertThat(result.hasNext()).isFalse();
        Assertions.assertThat(result.getContent()).hasSize(3);
    }

    private List<FirstInfo> saveThreeInfos() {
        return firstInfoRepository.saveAll(List.of(
                new FirstInfo().setDescription("A"),
                new FirstInfo().setDescription("B"),
                new FirstInfo().setDescription("C")
        ));
    }

    private Specification<FirstInfo> descriptionIs(String description) {
        return (root, cq, cb) -> cb.equal(root.get("description"), description);
    }

}
