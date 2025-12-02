package com.fkl.tasklet.auth.application.service;

import com.fkl.tasklet.auth.api.response.DashboardStatisticsResponse;
import com.fkl.tasklet.common.config.cache.CacheValueClient;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.enums.CachePrefixEnum;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.facade.JobHandlerFacade;
import com.fkl.tasklet.job.api.response.JobStatisticsResponse;
import com.fkl.tasklet.message.api.facade.MessageQueueFacade;
import com.fkl.tasklet.message.application.service.MessageQueueService;
import com.fkl.tasklet.notice.api.facade.NoticeRecordFacade;
import com.fkl.tasklet.notice.api.response.RecordStatisticsResponse;
import com.fkl.tasklet.notice.application.query.NoticeRecordQueryService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Objects;

/**
 * @author fkl
 * @since 2025/11/30 0:59
 */
@Service
public class DashboardService {
    @Resource
    private CacheValueClient cacheValueClient;
    @Resource
    private MessageQueueFacade messageQueueFacade;
    @Resource
    private JobHandlerFacade jobHandlerFacade;
    @Resource
    private NoticeRecordFacade noticeRecordFacade;


    public ResponseResult statistics() {
        Long orgId = CurrentUser.getOrganizationId();

        Double memorySize = cacheValueClient.getMemorySize();
        Double memoryUsage = cacheValueClient.getMemoryUsage();
        Long messageSendTotal = 0L;
        Object messageSendTotalObj = cacheValueClient.increment(CachePrefixEnum.MESSAGE_SEND_TOTAL.getCode() +
                orgId + "_" + LocalDate.now().toString());
        if (Objects.nonNull(messageSendTotalObj)) {
            messageSendTotal = (Long) messageSendTotalObj;
        }
        ResponseResult<Long> orgMessageInQueueTotalResult = messageQueueFacade.getOrgMessageInQueueTotal(orgId);
        if (!orgMessageInQueueTotalResult.isSuccess()) {
            return ResponseResult.error("获得统计数据失败");
        }
        Long messageInQueueTotal = orgMessageInQueueTotalResult.getData();
        ResponseResult<JobStatisticsResponse> jobStatisticsResult = jobHandlerFacade.getJobStatistics();
        if (!jobStatisticsResult.isSuccess()) {
            return ResponseResult.error("获得统计数据失败");
        }
        JobStatisticsResponse jobStatisticsResponse = jobStatisticsResult.getData();
        ResponseResult<RecordStatisticsResponse> recordStatisticsResult = noticeRecordFacade.getRecordStatistics();
        if (!recordStatisticsResult.isSuccess()) {
            return ResponseResult.error("获得统计数据失败");
        }
        RecordStatisticsResponse recordStatisticsResponse = recordStatisticsResult.getData();

        return ResponseResult.success(DashboardStatisticsResponse.builder()
                .memorySize(memorySize)
                .memoryUsage(memoryUsage)
                .messageSendTotal(messageSendTotal)
                .messageInQueueTotal(messageInQueueTotal)
                .taskHandleTotal(jobStatisticsResponse.getTaskHandleTotal())
                .taskHandleSuccess(jobStatisticsResponse.getTaskHandleSuccess())
                .taskHandleFail(jobStatisticsResponse.getTaskHandleFail())
                .taskRunning(jobStatisticsResponse.getTaskRunning())
                .sendDingDingTotal(recordStatisticsResponse.getSendDingDingTotal())
                .sendEmailTotal(recordStatisticsResponse.getSendEmailTotal())
                .sendSmsTotal(recordStatisticsResponse.getSendSmsTotal())
                .sendWechatTotal(recordStatisticsResponse.getSendWechatTotal())
                .build());
    }
}
