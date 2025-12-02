package com.fkl.tasklet.common.config.db;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

// MySQL 配置
@Component
@ConfigurationProperties("datasource.mysql")
@Data
public class MySqlDataSourceProperties {
    private String url;
    private String driverClassName;
    private String username;
    private String password;
}