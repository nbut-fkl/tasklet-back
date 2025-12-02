package com.fkl.tasklet.common.config.cache.config;

import com.fkl.tasklet.common.config.cache.CacheValueClient;
import com.fkl.tasklet.common.config.cache.RedisCacheValueClient;
import jakarta.annotation.Resource;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.RedisTemplate;

@Configuration
@EnableCaching
@ConditionalOnProperty(name = "tasklet.cache-type", havingValue = "redis")
public class RedisCacheConfig {
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    @Bean
    @Primary
    public CacheValueClient<String, Object> cacheTemplate() {
        return new RedisCacheValueClient<>(redisTemplate);
    }
}