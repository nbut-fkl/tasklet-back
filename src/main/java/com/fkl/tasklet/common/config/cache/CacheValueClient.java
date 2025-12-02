package com.fkl.tasklet.common.config.cache;

import com.fkl.tasklet.message.application.config.client.LocalMqClient;

import java.util.concurrent.TimeUnit;

/**
 * 通用缓存接口（支持内存、Redis 等实现）
 * 
 * @param <K> 键类型（建议用 String）
 * @param <V> 值类型
 */
public interface CacheValueClient<K, V> {

    /**
     * 添加缓存（使用默认过期时间）
     */
    void put(K key, V value);

    /**
     * 添加缓存（指定过期时间）
     */
    void put(K key, V value, long timeout, TimeUnit unit);

    /**
     * 获取缓存
     */
    V get(K key);

    /**
     * 删除缓存
     */
    void evict(K key);

    /**
     * 清空所有缓存
     */
    void clear();

    /**
     * 检查 key 是否存在（可选）
     */
    boolean contains(K key);

    Double getMemorySize();

    Double getMemoryUsage();

    Long increment(K key);
}