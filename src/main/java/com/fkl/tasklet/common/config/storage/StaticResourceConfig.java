package com.fkl.tasklet.common.config.storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
@ConditionalOnProperty(name = "tasklet.storage-type", havingValue = "local")
@Slf4j
public class StaticResourceConfig implements WebMvcConfigurer {

    @Value("${storage.dirName:tasklet}")
    private String localRootPath;

    @Value("${storage.resourceHandler:/tasklet/local/storage}")
    private String resourceHandler;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String absolutePath = Paths.get(localRootPath).toAbsolutePath().normalize().toString();
        String resourceLocation = "file:" + absolutePath + "\\";

        resourceHandler = resourceHandler + "/**";

        log.info("Mapping static resource: {} -> {}", resourceHandler, resourceLocation);

        registry.addResourceHandler(resourceHandler)
                .addResourceLocations(resourceLocation)
                // 设置缓存时间（秒）
                .setCachePeriod(3600);
    }
}