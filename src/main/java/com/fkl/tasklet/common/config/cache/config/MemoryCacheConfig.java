
package com.fkl.tasklet.common.config.cache.config;

import com.fkl.tasklet.common.config.cache.CacheValueClient;
import com.fkl.tasklet.common.config.cache.InMemoryCacheValueClient;
import org.springframework.cache.annotation.EnableCaching;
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
    public CacheValueClient<String, Object> cacheTemplate() {
        return new InMemoryCacheValueClient<>();
    }
}