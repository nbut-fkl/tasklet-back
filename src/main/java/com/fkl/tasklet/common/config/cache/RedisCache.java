// common/cache/RedisCache.java
package com.fkl.tasklet.common.config.cache;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.concurrent.TimeUnit;

public class RedisCache<K, V> implements Cache<K, V> {

    private final RedisTemplate<K, V> redisTemplate;
    private final long defaultTimeout;
    private final TimeUnit defaultTimeUnit;

    /**
     * 构造 Redis 缓存
     *
     * @param redisTemplate     Spring 的 RedisTemplate（需提前配置好序列化）
     * @param defaultTimeout    默认过期时间（数值）
     * @param defaultTimeUnit   默认过期时间单位
     */
    public RedisCache(RedisTemplate<K, V> redisTemplate, long defaultTimeout, TimeUnit defaultTimeUnit) {
        this.redisTemplate = redisTemplate;
        this.defaultTimeout = defaultTimeout;
        this.defaultTimeUnit = defaultTimeUnit;
    }

    @Override
    public void put(K key, V value) {
        ValueOperations<K, V> ops = redisTemplate.opsForValue();
        if (defaultTimeout > 0) {
            ops.set(key, value, defaultTimeout, defaultTimeUnit);
        } else {
            ops.set(key, value);
        }
    }

    @Override
    public void put(K key, V value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    @Override
    public V get(K key) {
        return redisTemplate.opsForValue().get(key);
    }

    @Override
    public void evict(K key) {
        redisTemplate.delete(key);
    }

    @Override
    public void clear() {
        // ⚠️ RedisTemplate 没有直接清空所有 key 的方法（出于安全）
        // 如果你确实需要，可以用 redisTemplate.getConnectionFactory().getConnection().flushDb()
        // 但一般不建议在生产环境使用！
        throw new UnsupportedOperationException("RedisCache does not support clear() for safety reasons.");
    }

    @Override
    public boolean contains(K key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
}