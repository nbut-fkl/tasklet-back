package com.fkl.tasklet.job.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Objects;

@Data
@TableName("job_scheduled")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JobScheduled {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long projectId;
    private Long executorId;
    private String name;
    private String code;
    private String cronExpression;
    private String jobHandler;
    private String jobPath;
    private String jobParams;
    private String initParams;
    private String preParams;
    private String processParams;
    private String postParams;
    private String killParams;
    private Integer status; // 0-停用，1-启用

    private Long creatorUserId;
    private Long orgId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Integer jobType; // 1-自动注册，2-手动创建，3-Glue脚本
    private String glueSource;
    private String glueType;
    private Long glueUpdateTime;
    private String glueBeanName;
    private LocalDateTime lastHeartbeat;

    private Long nextTriggerTime;
    /*
     * 路由策略
     * */
    private String routing;
    /*
     * 子任务 逗号分隔
     * */
    private String childrenId;
    /*
     * 阻塞处理策略
     * */
    private String blockHandle;
    /*
     * 任务超时时间 秒
     * */
    private Integer timeoutPeriod;
    /*
     * 重试次数
     * */
    private Integer retryNumber;
    /*
     * 通知配置ID
     * */
    private Long noticeConfigId;

    // -------------------------------------------
    @TableField(exist = false)
    private String executorUuid;
    @TableField(exist = false)
    private String executorName;
    @TableField(exist = false)
    private Integer executorType;
    @TableField(exist = false)
    private String executorAddress;
    @TableField(exist = false)
    private LocalDateTime executorCreateTime;
    @TableField(exist = false)
    private LocalDateTime executorLastHeartbeat;

    @TableField(exist = false)
    private JobProject jobProject;
    @TableField(exist = false)
    private JobProjectGroup jobProjectGroup;
    @TableField(exist = false)
    private JobHandler lastHandler;

    public JobScheduled(Long id, Long projectId, Long executorId, String name, String code, String cronExpression,
                        String jobHandler, String jobParams, Integer status, Long creatorUserId, Long orgId,
                        LocalDateTime createdAt, LocalDateTime updatedAt, Integer jobType, String glueSource,
                        LocalDateTime lastHeartbeat, Long nextTriggerTime) {
        this.id = id;
        this.projectId = projectId;
        this.executorId = executorId;
        this.name = name;
        this.code = code;
        this.cronExpression = cronExpression;
        this.jobHandler = jobHandler;
        this.jobParams = jobParams;
        this.status = status;
        this.creatorUserId = creatorUserId;
        this.orgId = orgId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.jobType = jobType;
        this.glueSource = glueSource;
        this.lastHeartbeat = lastHeartbeat;
        this.nextTriggerTime = nextTriggerTime;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof JobScheduled)) {
            return false;
        }
        JobScheduled that = (JobScheduled) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }


}