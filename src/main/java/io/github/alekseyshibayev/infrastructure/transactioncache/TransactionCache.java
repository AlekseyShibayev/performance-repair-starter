package io.github.alekseyshibayev.infrastructure.transactioncache;

import java.util.function.Predicate;
import java.util.function.Supplier;


/**
 * Thread-local cache scoped to current transaction.
 * Automatically cleared on transaction completion (commit/rollback).
 */
public interface TransactionCache {

    /**
     * Simplified method, use for single operations.
     */
    <V> V get(String cacheName, Supplier<V> supplier);

    /**
     * Use when need cached different values.
     * <p>
     * Cache name and identifier form a key.
     * For correct cache functionality, the identifier must implement custom equals() and hashCode() methods.
     */
    <K, V> V get(String cacheName, K identifier, Supplier<V> supplier);

    /**
     * The same as the previous methods, plus the feature to define a caching condition.
     * For example for cases with null or optional.
     */
    <K, V> V get(String cacheName, K identifier, Supplier<V> supplier, Predicate<V> addingCondition);

    /**
     * Clean all transaction cache.
     */
    void evict();

}
