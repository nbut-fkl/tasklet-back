package com.fkl.tasklet.job.application.cmd.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.fkl.tasklet.auth.domain.entity.AuthUser;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.enums.JobStepEnum;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.JobCallbackRequest;
import com.fkl.tasklet.job.api.request.JobStepCallbackRequest;
import com.fkl.tasklet.job.api.request.JobNoticeRequest;
import com.fkl.tasklet.job.application.cmd.JobHandlerCmdService;
import com.fkl.tasklet.job.application.service.JobCoreUtils;
import com.fkl.tasklet.job.application.service.JobHandleWebSocketHandler;
import com.fkl.tasklet.job.application.service.JobNoticeHandler;
import com.fkl.tasklet.job.application.service.JobScheduleAsyncHelper;
import com.fkl.tasklet.job.domain.JobHandleWebsocketEntity;
import com.fkl.tasklet.job.domain.entity.JobHandler;
import com.fkl.tasklet.job.domain.entity.JobScheduled;
import com.fkl.tasklet.job.domain.query.JobScheduledQuery;
import com.fkl.tasklet.job.domain.repository.JobHandlerRepository;
import com.fkl.tasklet.job.domain.repository.JobScheduledRepository;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
public class JobHandlerCmdCmdServiceImpl implements JobHandlerCmdService {
    @Resource
    private JobHandlerRepository jobHandlerRepository;
    @Resource
    private JobScheduledRepository jobScheduledRepository;
    @Resource
    private JobCoreUtils jobCoreUtils;
    @Resource
    private JobHandleWebSocketHandler jobHandleWebSocketHandler;
    @Resource
    private JobScheduleAsyncHelper jobScheduleAsyncHelper;
    @Resource
    private JobNoticeHandler jobNoticeHandler;

    @Override
    public ResponseResult callback(JobCallbackRequest request) {
        AuthUser user = jobCoreUtils.checkUser(request.getUsername(), request.getPassword(), request.getExecutorUuid());
        if (Objects.isNull(user)) {
            return ResponseResult.error("tasklet用户认证失败");
        }

        JobHandler jobHandler = jobHandlerRepository.selectByUniqueId(request.getUniqueId());
        jobHandler.setContMs(request.getContMs());
        jobHandler.setStatus(Objects.nonNull(request.getResult()) && request.getResult() ? 1 : 0);
        jobHandler.setErrorMessage(request.getErrorMessage());
        jobHandler.setErrorFullStack(request.getErrorFullMessage());
        jobHandler.setMethodResponse(JSON.toJSONString(request.getMethodResponse()));
        jobHandler.setCapturedLogs(JSON.toJSONString(request.getCapturedLogs()));
        jobHandler.setTraceId(request.getTraceId());
        jobHandler.setStartTime(request.getStartTime());
        jobHandler.setEndTime(request.getEndTime());
        jobHandlerRepository.update(jobHandler);

        JobScheduled jobScheduled = jobScheduledRepository.selectById(request.getJobId());
        if (Objects.nonNull(jobScheduled) && StringUtils.isNotEmpty(jobScheduled.getChildrenId())) {
            List<Long> scheduleIdList = Arrays.asList(jobScheduled.getChildrenId()
                    .split(",")).stream().map(Long::parseLong).collect(Collectors.toList());
            List<JobScheduled> jobScheduleds = jobScheduledRepository.selectList(JobScheduledQuery.builder()
                    .idList(scheduleIdList)
                    .build());
            jobScheduleAsyncHelper.triggerJobs(jobScheduleds);
        }

        return ResponseResult.success();
    }

    @Override
    public ResponseResult stepCallback(JobStepCallbackRequest request) {
        AuthUser user = jobCoreUtils.checkUser(request.getUsername(), request.getPassword(), request.getExecutorUuid());
        if (Objects.isNull(user)) {
            return ResponseResult.error("tasklet用户认证失败");
        }

        JobHandler jobHandler = jobHandlerRepository.selectByUniqueId(request.getUniqueId());
        jobHandler.setUniqueId(request.getUniqueId());
        jobHandler.setLastStep(request.getStep());
        jobHandler.setLastStepResult(request.getResult());
        String stepList = jobHandler.getStepList();
        if (StringUtils.isEmpty(stepList)) {
            stepList = request.getStep();
        } else {
            stepList = stepList + "," + request.getStep();
        }
        jobHandler.setStepList(stepList);
        JobStepEnum stepEnum = JobStepEnum.getByCode(request.getStep());
        if (Objects.nonNull(stepEnum)) {
            if (stepEnum.equals(JobStepEnum.INIT)) {
                jobHandler.setInitResult(request.getResult());
            }
            if (stepEnum.equals(JobStepEnum.PRE_PROCESS)) {
                jobHandler.setPreResult(request.getResult());
            }
            if (stepEnum.equals(JobStepEnum.PROCESS)) {
                jobHandler.setProcessResult(request.getResult());
            }
            if (stepEnum.equals(JobStepEnum.POST_PROCESS)) {
                jobHandler.setPostResult(request.getResult());
            }
            if (stepEnum.equals(JobStepEnum.KILL)) {
                jobHandler.setKillResult(request.getResult());
            }
        }

        jobHandlerRepository.update(jobHandler);

        toNoticeWebsocket(user, request.getStep(), request.getResult(), request.getJobId());

        return ResponseResult.success();
    }

    @Override
    public ResponseResult notice(JobNoticeRequest request) {
        AuthUser user = jobCoreUtils.checkUser(request.getUsername(), request.getPassword(), request.getExecutorUuid());
        if (Objects.isNull(user)) {
            return ResponseResult.error("tasklet用户认证失败");
        }
        request.setOrgId(user.getOrgId());
        ResponseResult noticeResult = jobNoticeHandler.jobNotice(request);
        if (!noticeResult.isSuccess()) {
            log.error("任务通知失败: {}", noticeResult.getMessage());
            return noticeResult;
        }
        return ResponseResult.success();
    }

    private void toNoticeWebsocket(AuthUser user, String step, String result, Long jobId) {
        List<String> tokenList = StpUtil.getTokenValueListByLoginId(user.getId());
        if (CollectionUtils.isNotEmpty(tokenList)) {
            jobHandleWebSocketHandler.notice(JobHandleWebsocketEntity.builder()
                    .tokenList(tokenList)
                    .data(JobHandleWebsocketEntity.JobHandleWebsocketData.builder()
                            .step(JobStepEnum.getDescByValue(step))
                            .result(result)
                            .jobId(jobId)
                            .build())
                    .build());
        }
    }

    /*
     * 权限判断  admin管理员返回null 表示可以查看全部数据
     * */
    private List<Long> permissionCheck() {
        String role = CurrentUser.getUserRole();
        if ("admin".equals(role)) {
            return null;
        }
        // TODO：权限判断
        return null;
    }
}
