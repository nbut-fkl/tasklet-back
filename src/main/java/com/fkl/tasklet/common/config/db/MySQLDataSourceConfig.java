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
@ConditionalOnProperty(name = "tasklet.db-type", havingValue = "mysql")
public class MySQLDataSourceConfig {

    @Resource
    private MySqlDataSourceProperties mySqlDataSourceProperties;

    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource.mysql")
    public DataSource dataSource() {
        return DataSourceBuilder.create()
                .url(mySqlDataSourceProperties.getUrl())
                .driverClassName(mySqlDataSourceProperties.getDriverClassName())
                .username(mySqlDataSourceProperties.getUsername())
                .password(mySqlDataSourceProperties.getPassword())
                .build();
    }
}