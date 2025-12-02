package com.fkl.tasklet.notice.application.service;

import com.alibaba.fastjson2.JSON;
import com.fkl.tasklet.auth.api.facade.AuthOrganizationFacade;
import com.fkl.tasklet.auth.domain.entity.AuthOrganization;
import com.fkl.tasklet.common.enums.NoticeConfigApplicationEnum;
import com.fkl.tasklet.common.enums.NoticeConfigBehaviorEnum;
import com.fkl.tasklet.common.enums.NoticeConfigTypeEnum;
import com.fkl.tasklet.common.enums.NoticeConfigWayEnum;
import com.fkl.tasklet.common.exception.BizException;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.facade.JobScheduledFacade;
import com.fkl.tasklet.job.domain.entity.JobProject;
import com.fkl.tasklet.job.domain.entity.JobProjectGroup;
import com.fkl.tasklet.job.domain.entity.JobScheduled;
import com.fkl.tasklet.notice.api.request.JobNoticeHandleRequest;
import com.fkl.tasklet.notice.api.request.SendJobNoticeRequest;
import com.fkl.tasklet.notice.application.cmd.NoticeRecordCmdService;
import com.fkl.tasklet.notice.application.query.NoticeConfigQueryService;
import com.fkl.tasklet.notice.application.query.NoticeDingConfigQueryService;
import com.fkl.tasklet.notice.domain.entity.NoticeConfig;
import com.fkl.tasklet.notice.domain.entity.NoticeDingConfig;
import com.fkl.tasklet.notice.domain.entity.NoticeRecord;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author fkl
 * @since 2025/11/28 0:44
 */
@Service
@Slf4j
public class JobNoticeHandleService {
    @Resource
    private NoticeConfigQueryService noticeConfigQueryService;

    @Resource
    private NoticeRecordCmdService noticeRecordCmdService;

    @Resource
    private JobScheduledFacade jobScheduledFacade;

    @Resource
    private SendEmailService sendEmailService;

    @Resource
    private AuthOrganizationFacade authOrganizationFacade;

    @Resource
    private SendSmsService sendJobNoticeSms;

    @Resource
    private SendDingDingService sendDingDingService;

    @Resource
    private NoticeDingConfigQueryService noticeDingConfigQueryService;

    @Transactional(rollbackFor = Exception.class)
    public ResponseResult handle(JobNoticeHandleRequest request) {
        ResponseResult<JobScheduled> jobExecutorResult = jobScheduledFacade.selectById(request.getJobId(), true, true);
        if (!jobExecutorResult.isSuccess() || jobExecutorResult.getData() == null) {
            throw new BizException("定时任务不存在");
        }
        JobScheduled jobScheduled = jobExecutorResult.getData();
        JobProject jobProject = jobScheduled.getJobProject();
        JobProjectGroup jobProjectGroup = jobScheduled.getJobProjectGroup();

        ResponseResult<NoticeConfig> noticeConfigResponseResult = noticeConfigQueryService.selectById(jobScheduled.getNoticeConfigId());
        NoticeConfig noticeConfig = noticeConfigResponseResult.getData();
        if (!noticeConfigResponseResult.isSuccess() || noticeConfig == null) {
            throw new BizException("通知配置不存在");
        }
        // 1.记录通知日志
        NoticeRecord data = NoticeRecord.builder()
                .application(NoticeConfigApplicationEnum.JOB.getCode())
                .orgId(jobScheduled.getOrgId())
                .jobId(jobScheduled.getId())
                .executorId(jobScheduled.getExecutorId())
                .groupName(Objects.nonNull(jobProjectGroup) ? jobProjectGroup.getName() : null)
                .projectName(Objects.nonNull(jobProject) ? jobProject.getName() : null)
                .jobName(jobScheduled.getName())
                .title(request.getTitle())
                .content(request.getContent())
                .level(NoticeConfigTypeEnum.getLevelByType(request.getTypeName()))
                .levelType(request.getTypeName())
                .jobNoticeConfig(JSON.toJSONString(noticeConfig))
                .build();

        // 2.通过通知配置获得通知方式
        if (!Arrays.asList(noticeConfig.getNoticeBehavior().split(",")).contains(NoticeConfigBehaviorEnum.getCodeByDesc(request.getBehaviorName()))) {
            log.warn("任务通知拦截，通知类型不存在【{}】", request.getBehaviorName());
            return ResponseResult.success();
        }
        List<String> noticeTypeList = Arrays.asList(noticeConfig.getNoticeType().split(","));
        if (!noticeTypeList.contains(NoticeConfigTypeEnum.ALL.getType())) {
            if (!noticeTypeList.contains(NoticeConfigTypeEnum.getCodeByDesc(request.getTypeName()))) {
                log.warn("任务通知拦截，通知行为不存在【{}】", request.getTypeName());
                return ResponseResult.success();
            }
        }

        // 3.实现不同渠道通知
        ResponseResult<AuthOrganization> orgResult = authOrganizationFacade.selectById(jobScheduled.getOrgId());
        if (!orgResult.isSuccess()) {
            throw new BizException("组织不存在");
        }
        AuthOrganization organization = orgResult.getData();
        SendJobNoticeRequest noticeRequest = SendJobNoticeRequest.builder()
                .appName(request.getAppName())
                .appAddress(request.getAppAddress())
                .executorUuid(request.getExecutorUuid())
                .behaviorName(request.getBehaviorName())
                .noticeTime(request.getNoticeTime())
                .orgCode(organization.getCode())
                .groupName(data.getGroupName())
                .projectName(data.getProjectName())
                .jobName(data.getJobName())
                .title(data.getTitle())
                .content(data.getContent())
                .level(data.getLevel())
                .levelType(data.getLevelType())
                .build();

        Integer dingCount = 0;
        Integer emailCount = 0;
        Integer smsCount = 0;
        Integer wechatCount = 0;
        for (String noticeWay : noticeConfig.getNoticeWay().split(",")) {
            if (NoticeConfigWayEnum.EMAIL.getCode().equals(noticeWay)) {
                for (String email : noticeConfig.getEmail().split(";")) {
                    if (sendEmailService.sendJobNoticeEmail(email, noticeRequest)) {
                        emailCount++;
                    }
                }
            } else if (NoticeConfigWayEnum.SMS.getCode().equals(noticeWay)) {
                for (String sms : noticeConfig.getSms().split(";")) {
                    if (sendJobNoticeSms.sendJobNoticeSms(sms, noticeRequest)) {
                        smsCount++;
                    }
                }
            } else if (NoticeConfigWayEnum.DING_DING.getCode().equals(noticeWay)) {
                List<Long> dingConfigIdList = Arrays.stream(noticeConfig.getDingDing().split(";"))
                        .map(Long::valueOf).collect(Collectors.toList());
                ResponseResult<List<NoticeDingConfig>> result = noticeDingConfigQueryService.selectByIdList(dingConfigIdList);
                if (!result.isSuccess()) {
                    throw new BizException("钉钉通知配置不存在");
                }
                if (!CollectionUtils.isEmpty(result.getData())) {
                    for (NoticeDingConfig noticeDingConfig : result.getData()) {
                        if (sendDingDingService.sendJobNoticeDingDing(noticeDingConfig.getSecret(),
                                noticeDingConfig.getToken(), noticeRequest)) {
                            dingCount++;
                        }
                    }
                }
            } else if (NoticeConfigWayEnum.WE_CHAT.getCode().equals(noticeWay)) {
                log.info("微信通知暂未实现");
                wechatCount++;
            }
        }

        data.setDingCount(dingCount);
        data.setEmailCount(emailCount);
        data.setSmsCount(smsCount);
        data.setWechatCount(wechatCount);
        ResponseResult noticeRecordResult = noticeRecordCmdService.save(data);
        if (!noticeRecordResult.isSuccess()) {
            throw new BizException("保存通知记录失败");
        }

        return ResponseResult.success();
    }
}
