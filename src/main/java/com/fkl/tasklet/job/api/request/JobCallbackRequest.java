package com.fkl.tasklet.job.api.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JobCallbackRequest {
    private String uniqueId;
    private Long jobId;
    private String executorUuid;
    private String username;
    private String password;
    private String jobName;
    private Long contMs;
    private Date startTime;
    private Date endTime;

    /*
     * 执行结果
     * */
    private Boolean result;
    /*
     * 执行结果信息
     * */
    private String errorMessage;
    /*
     * 执行结果详细信息
     * */
    private String errorFullMessage;
    /*
     * 方法返回的值
     * */
    private Object methodResponse;
    /*
     *traceId
     * */
    private String traceId;
    /*
     * 日志
     * */
    private List<String> capturedLogs;
}
