package com.fkl.tasklet.notice.api.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author fkl
 * @since 2025/11/30 14:07
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RecordStatisticsResponse {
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

    public static RecordStatisticsResponse buildEmpty() {
        return RecordStatisticsResponse.builder()
                .sendDingDingTotal(0L)
                .sendEmailTotal(0L)
                .sendSmsTotal(0L)
                .sendWechatTotal(0L)
                .build();
    }
}

