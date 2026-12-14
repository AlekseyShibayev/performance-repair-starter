package io.github.alekseyshibayev.infrastructure.entityfinder;

import io.github.alekseyshibayev.configuration.SpringBootTest;
import io.github.alekseyshibayev.infrastructure.entityfinder.model.CommonQuery;
import io.github.alekseyshibayev.infrastructure.entityfinder.model.CountQuery;
import io.github.alekseyshibayev.test_domain.entity.FirstInfo;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;

import java.time.Duration;
import java.util.List;

class EntityFinderTimeoutTest extends SpringBootTest {

    @Test
    void findList_with_timeout_test() {
        saveThreeInfos();

        List<FirstInfo> result = entityFinder.findList(
                new CommonQuery<>(FirstInfo.class)
                        .timeout(Duration.ofMillis(500)));

        Assertions.assertThat(result).hasSize(3);
    }

    @Test
    void findList_with_max_timeout_test() {
        saveThreeInfos();

        List<FirstInfo> result = entityFinder.findList(
                new CommonQuery<>(FirstInfo.class)
                        .timeout(Duration.ofMillis(2_147_483_000)));

        Assertions.assertThat(result).hasSize(3);
    }

    @Test
    void findList_without_timeout_test() {
        saveThreeInfos();

        List<FirstInfo> result = entityFinder.findList(new CommonQuery<>(FirstInfo.class));

        Assertions.assertThat(result).hasSize(3);
    }

    @Test
    void findList_with_sub_second_timeout_is_allowed() {
        saveThreeInfos();

        List<FirstInfo> result = entityFinder.findList(
                new CommonQuery<>(FirstInfo.class)
                        .timeout(Duration.ofMillis(100)));

        Assertions.assertThat(result).hasSize(3);
    }

    @Test
    void findSlice_with_timeout_test() {
        saveThreeInfos();

        Slice<FirstInfo> result = entityFinder.findSlice(
                new CommonQuery<>(FirstInfo.class)
                        .pageable(PageRequest.of(0, 2, Sort.by("description")))
                        .timeout(Duration.ofMillis(500)));

        Assertions.assertThat(result.getContent()).hasSize(2);
        Assertions.assertThat(result.hasNext()).isTrue();
    }

    @Test
    void count_with_timeout_test() {
        saveThreeInfos();

        Long count = entityFinder.count(
                new CountQuery<>(FirstInfo.class)
                        .timeout(Duration.ofMillis(500)));

        Assertions.assertThat(count).isEqualTo(3);
    }

    @Test
    void count_with_max_timeout_test() {
        saveThreeInfos();

        Long count = entityFinder.count(
                new CountQuery<>(FirstInfo.class)
                        .timeout(Duration.ofMillis(2_147_483_000)));

        Assertions.assertThat(count).isEqualTo(3);
    }

    @Test
    void count_without_timeout_test() {
        saveThreeInfos();

        Long count = entityFinder.count(new CountQuery<>(FirstInfo.class));

        Assertions.assertThat(count).isEqualTo(3);
    }

    private List<FirstInfo> saveThreeInfos() {
        return firstInfoRepository.saveAll(List.of(
                new FirstInfo().setDescription("A"),
                new FirstInfo().setDescription("B"),
                new FirstInfo().setDescription("C")
        ));
    }
}
