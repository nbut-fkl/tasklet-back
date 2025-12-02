package com.fkl.tasklet.common.config.db;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

// H2 配置
@Component
@ConfigurationProperties("datasource.h2")
@Data
public class H2DataSourceProperties {
    private String url;
    private String driverClassName;
    private String username;
    private String password;
}