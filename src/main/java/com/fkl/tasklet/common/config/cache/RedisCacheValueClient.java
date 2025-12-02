// common/cache/RedisCacheValueClient.java
package com.fkl.tasklet.common.config.cache;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;

import java.util.Properties;
import java.util.concurrent.TimeUnit;

import oshi.SystemInfo;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;

@Component
@ConditionalOnProperty(name = "tasklet.cache-type", havingValue = "redis")
public class RedisCacheValueClient<K, V> implements CacheValueClient<K, V> {

    private final RedisTemplate<K, V> redisTemplate;

    /**
     * 构造 Redis 缓存
     *
     * @param redisTemplate     Spring 的 RedisTemplate（需提前配置好序列化）
     */
    public RedisCacheValueClient(RedisTemplate<K, V> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void put(K key, V value) {
        ValueOperations<K, V> ops = redisTemplate.opsForValue();
        ops.set(key, value);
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
        throw new UnsupportedOperationException("RedisCacheValueClient does not support clear() for safety reasons.");
    }

    @Override
    public boolean contains(K key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    @Override
    public Double getMemorySize() {
        SystemInfo systemInfo = new SystemInfo();
        HardwareAbstractionLayer hardware = systemInfo.getHardware();
        GlobalMemory memory = hardware.getMemory();
        return memory.getTotal() / (1024.0 * 1024.0);
    }

    @Override
    public Double getMemoryUsage() {
        // 执行 INFO memory 命令
        Properties info = (Properties) redisTemplate.execute(
                (RedisCallback<Object>) connection -> connection.info("memory")
        );

        // 获取 used_memory 字段（单位：字节）
        String usedMemoryStr = info.getProperty("used_memory");
        if (usedMemoryStr != null) {
            long usedMemoryBytes = Long.parseLong(usedMemoryStr);
            return usedMemoryBytes / (1024.0 * 1024.0); // 转换为 MB
        }
        return 0.0;
    }

    @Override
    public Long increment(K key) {
        return redisTemplate.opsForValue().increment(key);
    }
}