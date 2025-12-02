package com.fkl.tasklet.job.domain.query;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class JobScheduledQuery {
    private Long id;
    private List<Long> idList;
    private Long projectId;
    private List<Long> projectIds;
    private Long executorId;
    private String name;
    private String code;
    private Integer status; // 0-停用，1-启用

    private Long creatorUserId;
    private Long orgId;

    private LocalDateTime createdAtStart;
    private LocalDateTime createdAtEnd;
    private LocalDateTime updatedAtStart;
    private LocalDateTime updatedAtEnd;

    private Integer jobType; // 1-自动注册，2-手动创建，3-Glue脚本

    private LocalDateTime lastHeartbeatStart;
    private LocalDateTime lastHeartbeatEnd;
    private Long nextTriggerTimeStart;
    private Long nextTriggerTimeEnd;
}
