package com.fkl.tasklet;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan({"com.fkl.tasklet.auth.infrastructure.mapper","com.fkl.tasklet.job.infrastructure.mapper",
        "com.fkl.tasklet.notice.infrastructure.mapper","com.fkl.tasklet.message.infrastructure.mapper"})
@EnableScheduling
public class TaskletApplication {
    public static void main(String[] args) {
        SpringApplication.run(TaskletApplication.class, args);
    }
}
