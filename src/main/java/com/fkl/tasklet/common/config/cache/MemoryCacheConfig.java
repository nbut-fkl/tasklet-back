
package com.fkl.tasklet.common.config.cache;

import org.springframework.boot.autoconfigure.cache.CacheProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@Configuration
@EnableCaching
@ConditionalOnProperty(name = "tasklet.cache-type", havingValue = "memory")
public class MemoryCacheConfig {

    @Bean
    @Primary
    public Cache<String, Object> cacheTemplate() {
        return new InMemoryCache<>(-1);
    }
}