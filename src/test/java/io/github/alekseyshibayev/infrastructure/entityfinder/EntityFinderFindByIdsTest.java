package io.github.alekseyshibayev.infrastructure.entityfinder;

import io.github.alekseyshibayev.configuration.SpringBootTest;
import io.github.alekseyshibayev.test_domain.entity.FirstInfo;
import org.assertj.core.api.Assertions;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

class EntityFinderFindByIdsTest extends SpringBootTest {

    @Test
    void findByIds_test() {
        var saved = saveThreeInfos();
        var ids = List.of(saved.get(0).getId(), saved.get(2).getId());

        transactionTemplate.executeWithoutResult(transactionStatus -> {
            List<FirstInfo> result = entityFinder.findByIds(ids, FirstInfo.class);

            Assertions.assertThat(result)
                    .hasSize(2)
                    .extracting(FirstInfo::getId)
                    .containsExactlyInAnyOrderElementsOf(ids);
        });
    }

    @Test
    void findByIds_with_empty_list_test() {
        saveThreeInfos();

        transactionTemplate.executeWithoutResult(transactionStatus -> {
            List<FirstInfo> result = entityFinder.findByIds(Collections.emptyList(), FirstInfo.class);

            Assertions.assertThat(result).isEmpty();
        });
    }

    @Test
    void findByIds_uses_first_level_cache_test() {
        var saved = saveThreeInfos();
        Statistics statistics = entityManager.getEntityManagerFactory()
                .unwrap(SessionFactory.class)
                .getStatistics();
        statistics.setStatisticsEnabled(true);

        try {
            transactionTemplate.executeWithoutResult(transactionStatus -> {
                var cached = entityManager.find(FirstInfo.class, saved.get(0).getId());
                statistics.clear();

                List<FirstInfo> result = entityFinder.findByIds(
                        List.of(saved.get(0).getId(), saved.get(1).getId()),
                        FirstInfo.class);

                Assertions.assertThat(result)
                        .hasSize(2)
                        .contains(cached);
                Assertions.assertThat(statistics.getEntityLoadCount())
                        .as("only entity absent in first level cache must be loaded from DB")
                        .isEqualTo(1);
            });
        } finally {
            statistics.setStatisticsEnabled(false);
        }
    }

    private List<FirstInfo> saveThreeInfos() {
        return firstInfoRepository.saveAll(List.of(
                new FirstInfo().setDescription("A"),
                new FirstInfo().setDescription("B"),
                new FirstInfo().setDescription("C")
        ));
    }

}
