package com.fkl.tasklet.common.config.db;

import jakarta.annotation.Resource;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;

@Configuration
@ConditionalOnProperty(name = "tasklet.db-type", havingValue = "h2")
public class H2DataSourceConfig {
    @Resource
    private H2DataSourceProperties h2DataSourceProperties;

    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource.h2")
    public DataSource dataSource() {
        return DataSourceBuilder.create()
                .url(h2DataSourceProperties.getUrl())
                .driverClassName(h2DataSourceProperties.getDriverClassName())
                .username(h2DataSourceProperties.getUsername())
                .password(h2DataSourceProperties.getPassword())
                .build();
    }
}