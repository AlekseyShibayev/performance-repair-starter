package io.github.alekseyshibayev.infrastructure.transactioncache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.function.Predicate;
import java.util.function.Supplier;


@Slf4j
@Service
@RequiredArgsConstructor
public class ThreadLocalTransactionCache implements TransactionCache {

    /**
     * Resource key for the cache bound to the current transaction.
     * The binding lives in the transaction's synchronization context, so a suspended transaction
     * keeps its own cache while an inner REQUIRES_NEW transaction gets an isolated one.
     */
    private final Object cacheResourceKey = new Object();

    @Override
    public <V> V get(String cacheName, Supplier<V> supplier) {
        return get(cacheName, CacheIdentifier.SINGLE_OPERATION, supplier);
    }

    @Override
    public <K, V> V get(String cacheName, K identifier, Supplier<V> supplier) {
        return get(cacheName, identifier, supplier, t -> true);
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

        Cache cache = getCache();
        if (cache == null) {
            V value = supplier.get();

            if (addingCondition.test(value)) {
                Cache newCache = Cache.init(cacheName, identifier, value);
                TransactionSynchronizationManager.bindResource(cacheResourceKey, newCache);
                registerCacheCleanup(newCache);
            }

            return value;
        } else {
            V cachedValue = cache.get(cacheName, identifier);

            if (cachedValue != null) {
                return cachedValue;
            } else {
                V value = supplier.get();
                if (addingCondition.test(value)) {
                    cache.put(cacheName, identifier, value);
                }
                return value;
            }
        }
    }

    private Cache getCache() {
        Object resource = TransactionSynchronizationManager.getResource(cacheResourceKey);
        return resource instanceof Cache ? (Cache) resource : null;
    }

    private void registerCacheCleanup(Cache cache) {
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void suspend() {
                        unbindCache(cache);
                    }

                    @Override
                    public void resume() {
                        TransactionSynchronizationManager.bindResource(cacheResourceKey, cache);
                    }

                    @Override
                    public void afterCompletion(int status) {
                        unbindCache(cache);
                    }
                }
        );
    }

    private void unbindCache(Cache cache) {
        if (getCache() == cache) {
            TransactionSynchronizationManager.unbindResource(cacheResourceKey);
        }
    }

    @Override
    public void evict() {
        Cache cache = getCache();
        if (cache != null) {
            cache.clear();
        }
    }

}
