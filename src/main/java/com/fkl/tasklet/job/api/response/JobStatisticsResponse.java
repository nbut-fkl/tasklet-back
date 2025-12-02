package com.fkl.tasklet.job.api.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author fkl
 * @since 2025/11/30 13:31
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JobStatisticsResponse {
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
}
