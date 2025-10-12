package com.fkl.tasklet.common.config.auth;

import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.dao.SaTokenDaoDefaultImpl;
import cn.dev33.satoken.dao.SaTokenDaoForRedisTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.RedisTemplate;

@Slf4j
@Configuration
public class SaTokenStorageConfig {

    @Value("${tasklet.cache-type:memory}")
    private String storageType;

    @Bean
    @Primary
    public SaTokenDao saTokenDao(RedisTemplate<String, Object> redisTemplate) {
        if ("redis".equalsIgnoreCase(storageType)) {
            log.info("Sa-Token 使用 Redis 存储");
            return new SaTokenDaoForRedisTemplate();
        } else if ("memory".equalsIgnoreCase(storageType)) {
            log.info("Sa-Token 使用本地内存存储");
            return new SaTokenDaoDefaultImpl();
        } else {
            throw new IllegalArgumentException("不支持的 tasklet.cache-type 配置值: " + storageType + "，仅支持 redis 或 memory");
        }
    }
}