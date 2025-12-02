package com.fkl.tasklet.job.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 任务执行记录实体类
 */
@Data
@Accessors(chain = true)
@TableName("job_handler")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JobHandler {

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /*
     * 唯一ID
     * */
    private String uniqueId;

    /**
     * 组织ID
     */
    private Long orgId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 任务ID
     */
    private Long jobId;

    /**
     * 业务唯一ID
     */
    private String traceId;

    /**
     * 执行器ID
     */
    private String executorUuid;

    /**
     * 触发时间
     */
    private Date triggerTime;

    /**
     * 实际任务开始时间
     */
    private Date startTime;

    /**
     * 实际任务结束时间
     */
    private Date endTime;

    /**
     * 执行时长（ms）
     */
    private Long contMs;

    /**
     * 状态 0：失败   1：成功   2：运行中
     */
    private Integer status;

    /**
     * 异常信息
     */
    private String errorMessage;

    /**
     * 异常栈信息
     */
    private String errorFullStack;

    /**
     * 返回值
     */
    @TableField
    private String methodResponse;

    /**
     * 日志信息
     */
    @TableField
    private String capturedLogs;

    /**
     * 是否删除（0-未删除，1-已删除）
     */
    @TableLogic
    private Boolean deleted;

    private String lastStep;

    private String stepList;

    private String lastStepResult;

    private String initResult;

    private String preResult;

    private String processResult;

    private String postResult;

    private String killResult;
}