package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import io.github.alekseyshibayev.configuration.SpringBootTest;
import io.github.alekseyshibayev.test_domain.entity.First;
import io.github.alekseyshibayev.test_domain.entity.FirstInfo;
import io.github.alekseyshibayev.test_domain.entity.Second;
import io.github.alekseyshibayev.test_domain.entity.SecondInfo;
import io.github.alekseyshibayev.test_domain.entity.Third;
import io.github.alekseyshibayev.test_domain.entity.ThirdDescription;
import io.github.alekseyshibayev.test_domain.entity.ThirdInfo;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

class DynamicEntityGraphHibernateTest extends SpringBootTest {

    @Test
    void findList_with_deep_entity_graph_loads_all_children() {
        saveFirstWithSecondAndThird();

        List<Second> result = entityFinder.findList(
                new CommonQuery<>(Second.class)
                        .with("thirds", "thirdInfo")
                        .with("thirds", "thirdDescription"));

        Assertions.assertThat(result).hasSize(1);
        Third third = result.get(0).getThirds().get(0);
        Assertions.assertThat(third.getThirdInfo().getDescription()).isEqualTo("T");
        Assertions.assertThat(third.getThirdDescription().getDescription()).isEqualTo("TD");
    }

    private void saveFirstWithSecondAndThird() {
        First first = new First().setFirstInfo(new FirstInfo().setDescription("F"));
        Second second = new Second()
                .setFirst(first)
                .setSecondInfo(new SecondInfo().setDescription("S"));
        Third third = new Third()
                .setThirdInfo(new ThirdInfo().setDescription("T"))
                .setThirdDescription(new ThirdDescription().setDescription("TD"));
        second.getThirds().add(third);
        third.setSecond(second);
        first.getSeconds().add(second);
        firstRepository.saveAndFlush(first);
    }

}
