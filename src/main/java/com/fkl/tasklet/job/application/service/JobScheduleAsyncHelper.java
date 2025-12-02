package com.fkl.tasklet.job.application.service;

import com.fkl.tasklet.common.enums.JobScheduledGlueTypeEnum;
import com.fkl.tasklet.common.enums.JobScheduledTypeEnum;
import com.fkl.tasklet.common.exception.BizException;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.common.utils.CronUtils;
import com.fkl.tasklet.common.utils.LogUtil;
import com.fkl.tasklet.job.api.request.TriggerAutoJobRequest;
import com.fkl.tasklet.job.api.request.TriggerManualJobRequest;
import com.fkl.tasklet.job.application.service.glue.EagerGlueHandler;
import com.fkl.tasklet.job.application.service.glue.LazyGlueHandler;
import com.fkl.tasklet.job.domain.entity.JobHandler;
import com.fkl.tasklet.job.domain.entity.JobScheduled;
import com.fkl.tasklet.job.domain.repository.JobHandlerRepository;
import com.fkl.tasklet.job.domain.repository.JobScheduledRepository;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@Slf4j
public class JobScheduleAsyncHelper {

    @Value("${tasklet.time-zone:Asia/Shanghai}")
    private String timeZone;
    @Resource
    private JobScheduledRepository jobScheduledRepository;
    @Resource
    private JobHandlerRepository jobHandlerRepository;
    @Resource
    private LazyGlueHandler lazyGlueHandler;
    @Resource
    private EagerGlueHandler eagerGlueHandler;
    @Resource
    private RoutingHandler routingHandler;

    /*
     * 触发任务（异步执行） TODO：对于如果执行器的定时任务阻塞的任务 1。记录日志 2.mq 3.发送邮件 4.支持params
     * */
    @Async
    public void triggerJobs(List<JobScheduled> jobScheduleds) {
        Date now = new Date();
        // 发送http请求给执行器
        jobScheduleds.stream().forEach(job -> {
            JobHandler jobHandler = JobHandler.builder()
                    .uniqueId(UUID.randomUUID().toString())
                    .orgId(job.getOrgId())
                    .userId(job.getCreatorUserId())
                    .jobId(job.getId())
                    .traceId(UUID.randomUUID().toString())
                    .executorUuid(job.getExecutorUuid())
                    .triggerTime(now)
                    .status(2)
                    .deleted(false)
                    .build();
            // 插入执行数据
            jobHandlerRepository.insertData(jobHandler);
            String handlerUniqueId = jobHandler.getUniqueId();
            try {
                /*
                 * TODO: 任务超时、重试
                 * */
                // 异步发送请求
                if (JobScheduledTypeEnum.AUTO_REGISTER.getCode().equals(job.getJobType())) {
                    // 自动注册
                    TriggerAutoJobRequest request = TriggerAutoJobRequest.builder()
                            .uniqueId(handlerUniqueId)
                            .jobId(job.getId())
                            .jobName(job.getName())
                            .param(null)
                            .build();
                    request.setRouting(job.getRouting());
                    routingHandler.triggerRouting(request, job, "/tasklet/bean/auto/trigger");
                } else if (JobScheduledTypeEnum.MANUAL_REGISTER.getCode().equals(job.getJobType())) {
                    // 手动注册
                    TriggerManualJobRequest request = TriggerManualJobRequest.builder()
                            .uniqueId(handlerUniqueId)
                            .jobId(job.getId())
                            .executorUuid(job.getExecutorUuid())
                            .className(job.getJobHandler())
                            .classPath(job.getJobPath())
                            .initContext(job.getInitParams())
                            .preProcessContext(job.getPreParams())
                            .processContext(job.getProcessParams())
                            .postProcessContext(job.getPostParams())
                            .killContext(job.getKillParams())
                            .blockHandle(job.getBlockHandle())
                            .timeoutPeriod(job.getTimeoutPeriod())
                            .build();
                    request.setRouting(job.getRouting());
                    routingHandler.triggerRouting(request, job, "/tasklet/bean/manual/trigger");
                } else if (JobScheduledTypeEnum.GULE.getCode().equals(job.getJobType())) {
                    // glue模式
                    ResponseResult glueResult = null;
                    if (JobScheduledGlueTypeEnum.LAZY.getCode().equals(job.getGlueType())) {
                        glueResult = lazyGlueHandler.trigger(job, handlerUniqueId);
                    } else if (JobScheduledGlueTypeEnum.EAGER.getCode().equals(job.getGlueType())) {
                        glueResult = eagerGlueHandler.trigger(job, handlerUniqueId);
                    } else {
                        glueResult = ResponseResult.error("不支持的glue类型");
                    }

                    if (!glueResult.isSuccess()) {
                        throw new BizException(glueResult.getMessage());
                    }
                }

            } catch (Exception e) {
                jobHandler.setErrorMessage(e.getLocalizedMessage());
                jobHandler.setErrorFullStack(LogUtil.getStackTraceAsString(e));
                jobHandler.setStatus(0);
                jobHandlerRepository.saveOrUpdate(jobHandler);
                log.error("触发任务失败, jobId={}", job.getId(), e);
            }
        });
        // 计算下一次执行时间
        jobScheduleds.forEach(job -> {
            job.setNextTriggerTime(CronUtils.getNextTriggerTime(job.getCronExpression(), timeZone, now, null));
        });
        jobScheduledRepository.saveOrUpdate(jobScheduleds);
    }
}
