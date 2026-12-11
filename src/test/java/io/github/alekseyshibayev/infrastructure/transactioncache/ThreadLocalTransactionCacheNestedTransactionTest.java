package io.github.alekseyshibayev.infrastructure.transactioncache;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import static org.springframework.transaction.TransactionDefinition.PROPAGATION_REQUIRED;
import static org.springframework.transaction.TransactionDefinition.PROPAGATION_REQUIRES_NEW;

/**
 * Verifies that the cache is scoped to the current transaction and that
 * a nested REQUIRES_NEW transaction does not share or wipe the outer cache.
 */
class ThreadLocalTransactionCacheNestedTransactionTest {

    private static final String CACHE_NAME = "cacheName";

    private final ThreadLocalTransactionCache transactionCache = new ThreadLocalTransactionCache();

    private final AbstractPlatformTransactionManager transactionManager = new NoOpTransactionManager();

    @Test
    void requiresNewTransactionHasIsolatedCacheAndKeepsOuterCache() {
        TransactionTemplate outerTemplate = new TransactionTemplate(transactionManager);
        outerTemplate.setPropagationBehavior(PROPAGATION_REQUIRED);

        TransactionTemplate innerTemplate = new TransactionTemplate(transactionManager);
        innerTemplate.setPropagationBehavior(PROPAGATION_REQUIRES_NEW);

        outerTemplate.executeWithoutResult(outerStatus -> {
            Assertions.assertThat(transactionCache.get(CACHE_NAME, "key", () -> "outer")).isEqualTo("outer");
            Assertions.assertThat(transactionCache.get(CACHE_NAME, "key", () -> "outer-changed")).isEqualTo("outer");

            innerTemplate.executeWithoutResult(innerStatus -> {
                // Inner transaction must not see the outer transaction's cached value.
                Assertions.assertThat(transactionCache.get(CACHE_NAME, "key", () -> "inner")).isEqualTo("inner");
                Assertions.assertThat(transactionCache.get(CACHE_NAME, "key", () -> "inner-changed")).isEqualTo("inner");

                transactionCache.evict();
                Assertions.assertThat(transactionCache.get(CACHE_NAME, "key", () -> "inner-after-evict"))
                        .isEqualTo("inner-after-evict");
            });

            // Inner transaction completion (including its evict) must not wipe the outer cache.
            Assertions.assertThat(transactionCache.get(CACHE_NAME, "key", () -> "outer-after-inner")).isEqualTo("outer");
        });

        // Everything is cleaned up after the outer transaction completes.
        Assertions.assertThat(transactionCache.get(CACHE_NAME, "key", () -> "after-outer"))
                .isEqualTo("after-outer");
    }

    @Test
    void requiresNewTransactionWithItsOwnCacheDoesNotAffectOuterCache() {
        TransactionTemplate outerTemplate = new TransactionTemplate(transactionManager);
        outerTemplate.setPropagationBehavior(PROPAGATION_REQUIRED);

        TransactionTemplate innerTemplate = new TransactionTemplate(transactionManager);
        innerTemplate.setPropagationBehavior(PROPAGATION_REQUIRES_NEW);

        outerTemplate.executeWithoutResult(outerStatus -> {
            Assertions.assertThat(transactionCache.get(CACHE_NAME, () -> "outer")).isEqualTo("outer");

            innerTemplate.executeWithoutResult(innerStatus -> {
                // Single-operation cache in the inner transaction is independent.
                Assertions.assertThat(transactionCache.get(CACHE_NAME, () -> "inner")).isEqualTo("inner");
            });

            Assertions.assertThat(transactionCache.get(CACHE_NAME, () -> "outer-after-inner")).isEqualTo("outer");
        });
    }

    private static class NoOpTransactionManager extends AbstractPlatformTransactionManager {

        @Override
        protected Object doGetTransaction() {
            return new Object();
        }

        @Override
        protected void doBegin(Object transaction, TransactionDefinition definition) {
            // no-op
        }

        @Override
        protected void doCommit(DefaultTransactionStatus status) {
            // no-op
        }

        @Override
        protected void doRollback(DefaultTransactionStatus status) {
            // no-op
        }
    }

}
