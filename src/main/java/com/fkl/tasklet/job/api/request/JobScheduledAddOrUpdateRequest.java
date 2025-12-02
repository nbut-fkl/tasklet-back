package com.fkl.tasklet.job.api.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class JobScheduledAddOrUpdateRequest {
    private Long id;
    private Long projectId;
    private Long executorId;
    private Integer jobType; // 1-自动注册，2-手动创建，3-Glue脚本
    private String name;
    private String code;
    private String cronExpression;
    private String jobHandler;
    private String jobParams;
    private Integer status; // 0-停用，1-启用

    // 手动创建参数
    private String initParams;
    private String preParams;
    private String processParams;
    private String postParams;
    private String killParams;
    // GULE配置
    private String glueType;
    private String glueSource;
    private String glueBeanName;

    // 高级配置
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
}
