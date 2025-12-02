// common/cache/InMemoryCacheValueClient.java
package com.fkl.tasklet.common.config.cache;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.openjdk.jol.info.GraphLayout;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import oshi.SystemInfo;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnProperty(name = "tasklet.cache-type", havingValue = "memory")
@Slf4j
public class InMemoryCacheValueClient<K, V> implements CacheValueClient<K, V> {

    /**
     * 特殊值：表示缓存项永不过期
     */
    private static final long INFINITE_TTL_NANOS = -1L;

    private final Map<K, CacheEntry<V>> cache = new ConcurrentHashMap<>();

    private final long defaultTtlNanos; // -1 表示默认永不过期


    public InMemoryCacheValueClient() {
        this.defaultTtlNanos = INFINITE_TTL_NANOS;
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

    @Data
    private static class CacheEntry<V> {
        final V value;
        final long expireTimeNanos; // -1 表示永不过期

        CacheEntry(V value, long expireTimeNanos) {
            this.value = value;
            this.expireTimeNanos = expireTimeNanos;
        }
    }

    /*
     * 每五分钟执行一次清除过期数据、获得内存大小
     * */
    @Scheduled(cron = "0 */5 * * * ?")
    private void clearExpireData() {
        cache.forEach((key, value) -> {
            // 处理过期数据
            if (value.expireTimeNanos != INFINITE_TTL_NANOS && System.nanoTime() >= value.expireTimeNanos) {
                cache.remove(key);
                log.info("清除过期数据,key：{},value：{}", key, value);
            }
        });
        log.info("当前缓存大小：{}M", getMemoryUsage());
    }

    /*
     * 获得内存占用大小
     * */
    @Override
    public Double getMemoryUsage() {
        long totalBytes = GraphLayout.parseInstance(cache).totalSize();
        return Math.round(totalBytes / (1024 * 1024) * 100) / 100.0;
    }

    @Override
    public Long increment(K key) {
        Long currentValue = (Long) get(key);
        Long newValue = (currentValue == null) ? 1L : currentValue + 1L;
        put(key, (V) newValue);
        return newValue;
    }

    @Override
    public Double getMemorySize() {
        SystemInfo systemInfo = new SystemInfo();
        HardwareAbstractionLayer hardware = systemInfo.getHardware();
        GlobalMemory memory = hardware.getMemory();
        return memory.getTotal() / (1024.0 * 1024.0);
    }

}