package com.fkl.tasklet.job.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("job_projects")
public class JobProject {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long orgId;
    private String executorUuid;

    private Long projectGroupId;
    private String name;
    private String code;
    private String description;
    private Long creatorUserId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}