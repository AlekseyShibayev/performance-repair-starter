package io.github.alekseyshibayev.infrastructure.transactioncache;

import io.github.alekseyshibayev.configuration.SpringBootTest;
import io.github.alekseyshibayev.test_domain.entity.FirstInfo;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

class ThreadLocalTransactionCacheTest extends SpringBootTest {

    private static final String CACHE_NAME = "cacheName";

    @Autowired
    private TransactionCache transactionCache;

    @Test
    void without_transaction_get_single_operation() {
        Assertions.assertThat(transactionCache.get(CACHE_NAME, () -> "1_")).isEqualTo("1_");
        Assertions.assertThat(transactionCache.get(CACHE_NAME, () -> "2_")).isEqualTo("2_");

        transactionCache.evict();
    }

    @Test
    void with_transaction_get_single_operation() {
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            Assertions.assertThat(transactionCache.get(CACHE_NAME, () -> "1_")).isEqualTo("1_");
            Assertions.assertThat(transactionCache.get(CACHE_NAME, () -> "2_")).isEqualTo("1_");
        });

        Assertions.assertThat(transactionCache.get(CACHE_NAME, () -> "3_")).isEqualTo("3_");

        transactionCache.evict();
    }

    @Test
    void with_transaction_different_identifiers_get_multi_operation() {
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            Assertions.assertThat(transactionCache.get(CACHE_NAME, "key_1", () -> "1_")).isEqualTo("1_");
            Assertions.assertThat(transactionCache.get(CACHE_NAME, "key_1", () -> "2_")).isEqualTo("1_");
            Assertions.assertThat(transactionCache.get(CACHE_NAME, "key_2", () -> "2_")).isEqualTo("2_");
            Assertions.assertThat(transactionCache.get(CACHE_NAME, "key_2", () -> "3_")).isEqualTo("2_");
        });
        Assertions.assertThat(transactionCache.get(CACHE_NAME, "key_1", () -> "2_")).isEqualTo("2_");
        Assertions.assertThat(transactionCache.get(CACHE_NAME, "key_1", () -> "3_")).isEqualTo("3_");
        Assertions.assertThat(transactionCache.get(CACHE_NAME, "key_2", () -> "3_")).isEqualTo("3_");

        transactionCache.evict();
    }

    @Test
    void with_transaction_different_identifiers_and_adding_condition_get_multi_operation() {
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            Assertions.assertThat(transactionCache.get(CACHE_NAME, "key_1", () -> "1_", s -> false)).isEqualTo("1_");
            Assertions.assertThat(transactionCache.get(CACHE_NAME, "key_1", () -> "2_", s -> true)).isEqualTo("2_");
            Assertions.assertThat(transactionCache.get(CACHE_NAME, "key_1", () -> "3_", s -> false)).isEqualTo("2_");
        });
        Assertions.assertThat(transactionCache.get(CACHE_NAME, "key_1", () -> "1_", s -> true)).isEqualTo("1_");
        Assertions.assertThat(transactionCache.get(CACHE_NAME, "key_1", () -> "2_", s -> true)).isEqualTo("2_");
        Assertions.assertThat(transactionCache.get(CACHE_NAME, "key_1", () -> "3_", s -> true)).isEqualTo("3_");

        transactionCache.evict();
    }

    @Test
    void with_transaction_null_value_not_cached_by_default() {
        AtomicInteger supplierCallCount = new AtomicInteger();

        transactionTemplate.executeWithoutResult(transactionStatus -> {
            transactionCache.get(CACHE_NAME, () -> {
                supplierCallCount.incrementAndGet();
                return null;
            });
            transactionCache.get(CACHE_NAME, () -> {
                supplierCallCount.incrementAndGet();
                return null;
            });
            transactionCache.get(CACHE_NAME, "key_1", () -> {
                supplierCallCount.incrementAndGet();
                return null;
            });
            transactionCache.get(CACHE_NAME, "key_1", () -> {
                supplierCallCount.incrementAndGet();
                return null;
            });

            Assertions.assertThat(supplierCallCount).hasValue(4);
        });

        transactionCache.evict();
    }

    @Test
    void with_transaction_null_value_cached_and_supplier_called_once() {
        AtomicInteger supplierCallCount = new AtomicInteger();

        transactionTemplate.executeWithoutResult(transactionStatus -> {
            Object first = transactionCache.get(CACHE_NAME, CacheIdentifier.SINGLE_OPERATION, () -> {
                supplierCallCount.incrementAndGet();
                return null;
            }, Objects::isNull);
            Object second = transactionCache.get(CACHE_NAME, CacheIdentifier.SINGLE_OPERATION, () -> {
                supplierCallCount.incrementAndGet();
                return null;
            }, Objects::isNull);

            Assertions.assertThat(first).isNull();
            Assertions.assertThat(second).isNull();
            Assertions.assertThat(supplierCallCount).hasValue(1);
        });

        transactionCache.evict();
    }

    @Test
    void with_transaction_null_value_not_cached_when_adding_condition_rejects_it() {
        AtomicInteger supplierCallCount = new AtomicInteger();

        transactionTemplate.executeWithoutResult(transactionStatus -> {
            transactionCache.get(CACHE_NAME, "key_1", () -> {
                supplierCallCount.incrementAndGet();
                return null;
            }, Objects::nonNull);
            transactionCache.get(CACHE_NAME, "key_1", () -> {
                supplierCallCount.incrementAndGet();
                return null;
            }, Objects::nonNull);

            Assertions.assertThat(supplierCallCount).hasValue(2);
        });

        transactionCache.evict();
    }

    @Test
    void with_transaction_evict_after_null_value_calls_supplier_again() {
        AtomicInteger supplierCallCount = new AtomicInteger();

        transactionTemplate.executeWithoutResult(transactionStatus -> {
            transactionCache.get(CACHE_NAME, CacheIdentifier.SINGLE_OPERATION, () -> {
                supplierCallCount.incrementAndGet();
                return null;
            }, v -> true);
            transactionCache.evict();
            transactionCache.get(CACHE_NAME, CacheIdentifier.SINGLE_OPERATION, () -> {
                supplierCallCount.incrementAndGet();
                return null;
            }, v -> true);

            Assertions.assertThat(supplierCallCount).hasValue(2);
        });

        transactionCache.evict();
    }

    @Test
    void with_transaction_null_values_are_cached_per_identifier() {
        AtomicInteger supplierCallCount = new AtomicInteger();

        transactionTemplate.executeWithoutResult(transactionStatus -> {
            transactionCache.get(CACHE_NAME, "key_1", () -> {
                supplierCallCount.incrementAndGet();
                return null;
            }, v -> true);
            transactionCache.get(CACHE_NAME, "key_2", () -> {
                supplierCallCount.incrementAndGet();
                return null;
            }, v -> true);
            transactionCache.get(CACHE_NAME, "key_1", () -> {
                supplierCallCount.incrementAndGet();
                return null;
            }, v -> true);

            Assertions.assertThat(supplierCallCount).hasValue(2);
        });

        transactionCache.evict();
    }

    @Test
    void with_transaction_null_value_and_identifier_cached_and_supplier_called_once() {
        AtomicInteger supplierCallCount = new AtomicInteger();

        transactionTemplate.executeWithoutResult(transactionStatus -> {
            Object first = transactionCache.get(CACHE_NAME, "key_1", () -> {
                supplierCallCount.incrementAndGet();
                return null;
            }, Objects::isNull);
            Object second = transactionCache.get(CACHE_NAME, "key_1", () -> {
                supplierCallCount.incrementAndGet();
                return null;
            }, Objects::isNull);

            Assertions.assertThat(first).isNull();
            Assertions.assertThat(second).isNull();
            Assertions.assertThat(supplierCallCount).hasValue(1);
        });

        transactionCache.evict();
    }

    @Test
    void object_get_single_operation() {
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            Assertions.assertThat(transactionCache.get(CACHE_NAME, () -> new FirstInfo().setDescription("1_")).getDescription())
                    .isEqualTo("1_");
        });

        transactionCache.evict();
    }

    @Test
    void object_list_get_single_operation() {
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            List<FirstInfo> result = transactionCache.get(CACHE_NAME, () -> List.of(new FirstInfo().setDescription("1_")));
            Assertions.assertThat(result.stream().map(FirstInfo::getDescription).toList()).containsSequence("1_");
        });

        transactionCache.evict();
    }

    @Test
    void object_list_get_multi_operation() {
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            List<FirstInfo> result1 = transactionCache.get(CACHE_NAME, "id_1", () -> List.of(
                    new FirstInfo().setDescription("1_")
            ));
            List<FirstInfo> result2 = transactionCache.get(CACHE_NAME, "id_2", () -> List.of(
                    new FirstInfo().setDescription("2_"),
                    new FirstInfo().setDescription("3_")
            ));

            Assertions.assertThat(result1.stream().map(FirstInfo::getDescription).toList()).containsSequence("1_");
            Assertions.assertThat(result2.stream().map(FirstInfo::getDescription).toList()).containsExactlyInAnyOrder("2_", "3_");
        });

        transactionCache.evict();
    }

}
