package com.fkl.tasklet.common.config.cache;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
@ConditionalOnProperty(name = "tasklet.cache-type", havingValue = "redis")
public class RedisCacheConfig {

    @Bean
    @Primary
    public Cache<String, Object> cacheTemplate(RedisTemplate<String, Object> redisTemplate) {
        return new RedisCache<>(redisTemplate, -1, TimeUnit.SECONDS);
    }
}