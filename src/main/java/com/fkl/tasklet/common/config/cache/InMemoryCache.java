// common/cache/InMemoryCache.java
package com.fkl.tasklet.common.config.cache;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class InMemoryCache<K, V> implements Cache<K, V> {

    /**
     * 特殊值：表示缓存项永不过期
     */
    private static final long INFINITE_TTL_NANOS = -1L;

    private final Map<K, CacheEntry<V>> cache = new ConcurrentHashMap<>();
    private final long defaultTtlNanos; // -1 表示默认永不过期

    /**
     * 构造函数
     *
     * @param defaultExpireAfterWriteSeconds 默认过期时间（秒）
     *                                       若 <= 0，表示默认永不过期
     */
    public InMemoryCache(long defaultExpireAfterWriteSeconds) {
        if (defaultExpireAfterWriteSeconds <= 0) {
            this.defaultTtlNanos = INFINITE_TTL_NANOS;
        } else {
            this.defaultTtlNanos = TimeUnit.SECONDS.toNanos(defaultExpireAfterWriteSeconds);
        }
    }

    @Override
    public void put(K key, V value) {
        if (defaultTtlNanos == INFINITE_TTL_NANOS) {
            putInfinite(key, value);
        } else {
            put(key, value, defaultTtlNanos, TimeUnit.NANOSECONDS);
        }
    }

    @Override
    public void put(K key, V value, long timeout, TimeUnit unit) {
        if (timeout <= 0) {
            putInfinite(key, value);
        } else {
            long expireTimeNanos = System.nanoTime() + unit.toNanos(timeout);
            cache.put(key, new CacheEntry<>(value, expireTimeNanos));
        }
    }

    private void putInfinite(K key, V value) {
        cache.put(key, new CacheEntry<>(value, INFINITE_TTL_NANOS));
    }

    @Override
    public V get(K key) {
        CacheEntry<V> entry = cache.get(key);
        if (entry == null) {
            return null;
        }

        // 永久缓存：直接返回
        if (entry.expireTimeNanos == INFINITE_TTL_NANOS) {
            return entry.value;
        }

        // 检查是否过期
        if (System.nanoTime() >= entry.expireTimeNanos) {
            cache.remove(key); // 惰性删除
            return null;
        }

        return entry.value;
    }

    @Override
    public void evict(K key) {
        cache.remove(key);
    }

    @Override
    public void clear() {
        cache.clear();
    }

    @Override
    public boolean contains(K key) {
        return get(key) != null; // 利用 get 的过期清理逻辑
    }

    private static class CacheEntry<V> {
        final V value;
        final long expireTimeNanos; // -1 表示永不过期

        CacheEntry(V value, long expireTimeNanos) {
            this.value = value;
            this.expireTimeNanos = expireTimeNanos;
        }
    }
}