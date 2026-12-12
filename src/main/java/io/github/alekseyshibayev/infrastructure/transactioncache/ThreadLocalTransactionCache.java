package io.github.alekseyshibayev.infrastructure.transactioncache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.Supplier;


/**
 * Thread-local transaction cache. The cache is shared by all transactions of the same thread,
 * including nested {@code REQUIRES_NEW}/{@code NESTED} ones, and is cleared in
 * {@code afterCompletion} of the transaction that created it. See README.md for details.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ThreadLocalTransactionCache implements TransactionCache {

    private static final ThreadLocal<Cache> CACHE = ThreadLocal.withInitial(() -> null);

    @Override
    public <V> V get(String cacheName, Supplier<V> supplier) {
        return get(cacheName, CacheIdentifier.SINGLE_OPERATION, supplier);
    }

    @Override
    public <K, V> V get(String cacheName, K identifier, Supplier<V> supplier) {
        return get(cacheName, identifier, supplier, Objects::nonNull);
    }

    @Override
    public <K, V> V get(String cacheName, K identifier, Supplier<V> supplier, Predicate<V> addingCondition) {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            return getWithCache(cacheName, identifier, supplier, addingCondition);
        } else {
            log.warn("Transaction cache with cache name [{}] called without transaction. The call will not be cached.", cacheName);
            return supplier.get();
        }
    }

    private <K, V> V getWithCache(String cacheName, K identifier, Supplier<V> supplier, Predicate<V> addingCondition) {
        if (StringUtils.isBlank(cacheName)) {
            throw new IllegalArgumentException("Cache name must not be blank or null");
        }

        Cache cache = CACHE.get();
        if (cache == null) {
            V value = supplier.get();

            if (addingCondition.test(value)) {
                Cache newCache = Cache.init(cacheName, identifier, value);
                CACHE.set(newCache);
                registerCacheCleanup();
            }

            return value;
        } else {
            if (cache.contains(cacheName, identifier)) {
                return cache.get(cacheName, identifier);
            } else {
                V value = supplier.get();
                if (addingCondition.test(value)) {
                    cache.put(cacheName, identifier, value);
                }
                return value;
            }
        }
    }

    private void registerCacheCleanup() {
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        CACHE.remove();
                    }
                }
        );
    }

    @Override
    public void evict() {
        CACHE.remove();
    }

}
