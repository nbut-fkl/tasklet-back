package com.fkl.tasklet.common.config.auth;

import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.dao.SaTokenDaoDefaultImpl;
import cn.dev33.satoken.dao.SaTokenDaoForRedisTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.RedisTemplate;

@Slf4j
@Configuration
public class SaTokenStorageConfig {

    // 当配置为 redis 时，使用 RedisTemplate 方式
    @Bean
    @Primary
    @ConditionalOnProperty(name = "tasklet.cache-type", havingValue = "redis", matchIfMissing = false)
    public SaTokenDao saTokenDaoForRedis() {
        log.info("Sa-Token 使用 Redis 存储");
        return new SaTokenDaoForRedisTemplate();
    }

    // 当配置为 memory 或未配置时，使用内存方式
    @Bean
    @Primary
    @ConditionalOnProperty(name = "tasklet.cache-type", havingValue = "memory", matchIfMissing = true)
    public SaTokenDao saTokenDaoForMemory() {
        log.info("Sa-Token 使用本地内存存储");
        return new SaTokenDaoDefaultImpl();
    }
}