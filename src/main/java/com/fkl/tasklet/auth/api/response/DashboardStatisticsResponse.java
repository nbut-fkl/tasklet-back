package com.fkl.tasklet.auth.api.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author fkl
 * @since 2025/11/30 1:01
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class DashboardStatisticsResponse {
    /*
    * 内存总大小 MB
    * */
    private Double memorySize;
    /*
    * 内存占用大小 MB
    * */
    private Double memoryUsage;
    /*
    * 消息队列发送消息总数
    * */
    private Long messageSendTotal;
    /*
    * 消息在队列中的数量
    * */
    private Long messageInQueueTotal;
    /*
    * 任务调度总数量
    * */
    private Long taskHandleTotal;
    /*
    * 调度成功数量
    * */
    private Long taskHandleSuccess;
    /*
    * 调度失败数量
    * */
    private Long taskHandleFail;
    /*
    * 运行中数量/等待
    * */
    private Long taskRunning;
    /*
    * 发送钉钉通知数量
    * */
    private Long sendDingDingTotal;
    /*
    * 发送邮箱数量
    * */
    private Long sendEmailTotal;
    /*
    * 发送短信数量
    * */
    private Long sendSmsTotal;
    /*
    * 发送企业微信通知数量
    * */
    private Long sendWechatTotal;
}
