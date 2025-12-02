package com.fkl.tasklet.job.api.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class JobHandlerDto {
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
     * 用户ID
     */
    private Long userId;
    private String userName;

    /**
     * 任务ID
     */
    private Long jobId;
    private String jobName;
    private String jobCode;

    private String projectName;
    private String projectGroupName;

    /**
     * 业务唯一ID
     */
    private String traceId;

    /**
     * 执行器ID
     */
    private String executorUuid;
    private String executorName;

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
    private String methodResponse;

    /**
     * 日志信息
     */
    private String capturedLogs;

    /*
     * 最后一步
     * */
    private String lastStep;
    private String lastStepName;

    /*
     * 最后异步执行数据
     * */
    private String lastStepResult;

    /*
     * 初始化执行数据
     * */
    private String initResult;

    /*
     * 前置执行数据
     * */
    private String preResult;

    /*
     * 调度任务执行数据
     * */
    private String processResult;

    /*
     * 后置执行数据
     * */
    private String postResult;

    /*
     * json  任务销毁的执行数据
     * */
    private String killResult;
}
