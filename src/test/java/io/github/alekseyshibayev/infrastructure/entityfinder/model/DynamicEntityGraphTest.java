package io.github.alekseyshibayev.infrastructure.entityfinder.model;

import io.github.alekseyshibayev.configuration.SpringBootTest;
import io.github.alekseyshibayev.test_domain.entity.First;
import io.github.alekseyshibayev.test_domain.entity.FirstInfo;
import io.github.alekseyshibayev.test_domain.entity.Second;
import io.github.alekseyshibayev.test_domain.entity.SecondInfo;
import io.github.alekseyshibayev.test_domain.entity.Third;
import io.github.alekseyshibayev.test_domain.entity.ThirdInfo;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

class DynamicEntityGraphTest extends SpringBootTest {

    @Test
    void test_success_create() {
        DynamicEntityGraph dynamicEntityGraph = new DynamicEntityGraph()
                .with("type")
                .with("status")
                .with("children", "type")
                .with("children", "status");

        Assertions.assertThat(dynamicEntityGraph.toString())
                .isEqualTo("[type, status, children.type, children.status]");
    }

    @Test
    void to_string_lists_entity_graph_paths() {
        DynamicEntityGraph dynamicEntityGraph = new DynamicEntityGraph()
                .with("type")
                .with("children", "type")
                .with("children", "info");

        Assertions.assertThat(dynamicEntityGraph.toString())
                .isEqualTo("[type, children.type, children.info]");
    }

    @Test
    void test_negative_create() {
        Assertions.assertThatThrownBy(() -> new DynamicEntityGraph().with())
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void test_negative_create_null_path() {
        Assertions.assertThatThrownBy(() -> new DynamicEntityGraph().with((String[]) null))
                .isInstanceOf(IllegalArgumentException.class);
        Assertions.assertThatThrownBy(() -> new DynamicEntityGraph().with((String) null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void test_negative_create_blank_path() {
        Assertions.assertThatThrownBy(() -> new DynamicEntityGraph().with(""))
                .isInstanceOf(IllegalArgumentException.class);
        Assertions.assertThatThrownBy(() -> new DynamicEntityGraph().with(" "))
                .isInstanceOf(IllegalArgumentException.class);
        Assertions.assertThatThrownBy(() -> new DynamicEntityGraph().with("type", null))
                .isInstanceOf(IllegalArgumentException.class);
        Assertions.assertThatThrownBy(() -> new DynamicEntityGraph().with("type", ""))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void with_same_path_twice_does_not_duplicate_attributes() {
        saveFirstWithSecondAndThird();

        List<First> result = entityFinder.findList(
                new CommonQuery<>(First.class)
                        .with("seconds", "secondInfo")
                        .with("seconds", "secondInfo"));

        Assertions.assertThat(result).hasSize(1);
        Assertions.assertThat(result.get(0).getSeconds()).hasSize(1);
        Assertions.assertThat(result.get(0).getSeconds().get(0).getSecondInfo().getDescription())
                .isEqualTo("S");
    }

    @Test
    void prepare_graph_builds_nested_subgraphs() {
        saveFirstWithSecondAndThird();

        List<Second> result = entityFinder.findList(
                new CommonQuery<>(Second.class)
                        .with("thirds", "thirdInfo")
                        .with("secondInfo"));

        Assertions.assertThat(result).hasSize(1);
        Second second = result.get(0);
        Assertions.assertThat(second.getSecondInfo().getDescription()).isEqualTo("S");
        Assertions.assertThat(second.getThirds()).hasSize(1);
        Assertions.assertThat(second.getThirds().get(0).getThirdInfo().getDescription())
                .isEqualTo("T");
    }

    private void saveFirstWithSecondAndThird() {
        First first = new First().setFirstInfo(new FirstInfo().setDescription("F"));
        Second second = new Second()
                .setFirst(first)
                .setSecondInfo(new SecondInfo().setDescription("S"));
        Third third = new Third().setThirdInfo(new ThirdInfo().setDescription("T"));
        second.getThirds().add(third);
        third.setSecond(second);
        first.getSeconds().add(second);
        firstRepository.saveAndFlush(first);
    }

}
