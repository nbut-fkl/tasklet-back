package com.fkl.tasklet.job.api.config;

import cn.hutool.core.thread.ThreadFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class ThreadPoolConfig {
    @Bean("glueCheckExecutor")
    public ExecutorService glueCheckExecutor() {
        return Executors.newCachedThreadPool(
            new ThreadFactoryBuilder().setNamePrefix("glue-check-%d").build()
        );
    }

    @Bean("glueCompileExecutor")
    public ExecutorService glueCompileExecutor() {
        return Executors.newCachedThreadPool(
                new ThreadFactoryBuilder().setNamePrefix("glue-compile-%d").build()
        );
    }

}
