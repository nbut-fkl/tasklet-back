package com.fkl.tasklet.common.config.storage;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Data
@Component
public class StorageConfig {
    @Value("${storage.endpoint}")
    private String endpoint;
    @Value("${storage.fileHost}")
    private String fileHost;
    @Value("${storage.accessKey}")
    private String accessKey;
    @Value("${storage.secretKey}")
    private String secretKey;
    @Value("${storage.dirName}")
    private String dirName;
    @Value("${storage.resourceHandler}")
    private String resourceHandler;
}
