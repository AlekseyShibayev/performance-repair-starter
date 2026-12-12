package io.github.alekseyshibayev.infrastructure.transactioncache;

import org.springframework.lang.Nullable;

import java.util.HashMap;
import java.util.Map;


public class Cache {

    private final Map<String, Object> singleValues = new HashMap<>();
    private final Map<String, Map<?, ?>> multiValues = new HashMap<>();

    public static <K, V> Cache init(String cacheName, K identifier, V value) {
        Cache cache = new Cache();
        if (CacheIdentifier.SINGLE_OPERATION.equals(identifier)) {
            cache.singleValues.put(cacheName, value);
        } else {
            Map<K, V> tempMap = new HashMap<>();
            tempMap.put(identifier, value);
            cache.multiValues.put(cacheName, tempMap);
        }
        return cache;
    }

    /**
     * Checks whether a value for the given cache name and identifier was stored, including a stored null.
     */
    boolean contains(String cacheName, Object identifier) {
        if (CacheIdentifier.SINGLE_OPERATION.equals(identifier)) {
            return this.singleValues.containsKey(cacheName);
        } else {
            Map<?, ?> map = this.multiValues.get(cacheName);
            return map != null && map.containsKey(identifier);
        }
    }

    @Nullable
    public <K, V> V get(String cacheName, K identifier) {
        if (CacheIdentifier.SINGLE_OPERATION.equals(identifier)) {
            return (V) this.singleValues.get(cacheName);
        } else {
            Map<K, V> map = (Map<K, V>) this.multiValues.get(cacheName);
            return map == null ? null : map.get(identifier);
        }
    }

    public <K, V> void put(String cacheName, K identifier, V value) {
        if (CacheIdentifier.SINGLE_OPERATION.equals(identifier)) {
            this.singleValues.put(cacheName, value);
        } else {
            Map<K, V> map = (Map<K, V>) this.multiValues.get(cacheName);
            if (map == null) {
                Map<K, V> tempMap = new HashMap<>();
                tempMap.put(identifier, value);
                this.multiValues.put(cacheName, tempMap);
            } else {
                map.put(identifier, value);
            }
        }
    }

}
