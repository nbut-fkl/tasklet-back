package com.fkl.tasklet.job.application.cmd.impl;

import cn.hutool.core.bean.BeanUtil;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.enums.JobScheduledGlueTypeEnum;
import com.fkl.tasklet.common.enums.JobScheduledTypeEnum;
import com.fkl.tasklet.common.exception.BizException;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.common.utils.CronUtils;
import com.fkl.tasklet.job.api.request.JobScheduledAddOrUpdateRequest;
import com.fkl.tasklet.job.api.request.JobScheduledHandleOneRequest;
import com.fkl.tasklet.job.application.cmd.JobScheduledCmdService;
import com.fkl.tasklet.job.application.service.JobScheduleAsyncHelper;
import com.fkl.tasklet.job.application.service.JobScheduleHelper;
import com.fkl.tasklet.job.application.service.glue.EagerGlueHandler;
import com.fkl.tasklet.job.application.service.glue.LazyGlueHandler;
import com.fkl.tasklet.job.domain.entity.JobExecutor;
import com.fkl.tasklet.job.domain.entity.JobScheduled;
import com.fkl.tasklet.job.domain.query.JobScheduledQuery;
import com.fkl.tasklet.job.domain.repository.JobExecutorRepository;
import com.fkl.tasklet.job.domain.repository.JobScheduledRepository;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class JobScheduledCmdServiceImpl implements JobScheduledCmdService {
    @Resource
    private JobScheduledRepository jobScheduledRepository;
    @Resource
    private JobExecutorRepository jobExecutorRepository;

    @Value("${tasklet.time-zone:Asia/Shanghai}")
    private String timeZone;
    @Resource
    private JobScheduleHelper jobScheduleHelper;
    @Resource
    private JobScheduleAsyncHelper jobScheduleAsyncHelper;
    @Resource
    private LazyGlueHandler lazyGlueHandler;
    @Resource
    private EagerGlueHandler eagerGlueHandler;

    @Override
    @Transactional
    public ResponseResult add(JobScheduledAddOrUpdateRequest request) {
        JobExecutor jobExecutor = jobExecutorRepository.selectById(request.getExecutorId());
        if (Objects.isNull(jobExecutor)) {
            return ResponseResult.error("执行器不存在");
        }

        ResponseResult checkResult = prevCheck(request, jobExecutor);
        if (!checkResult.isSuccess()) {
            return checkResult;
        }

        Long userId = CurrentUser.getUserId();
        Long orgId = CurrentUser.getOrganizationId();
        LocalDateTime now = LocalDateTime.now();
        JobScheduled jobScheduled = BeanUtil.copyProperties(request, JobScheduled.class);

        JobScheduledQuery query = new JobScheduledQuery();
        query.setProjectId(request.getProjectId());
        query.setExecutorId(jobExecutor.getId());
        query.setCode(request.getCode());

        JobScheduled dbJobScheduled = jobScheduledRepository.selectOne(query);
        if (dbJobScheduled != null) {
            return ResponseResult.error("任务编码【{}】在项目中已存在", request.getCode());
        }

        jobScheduled.setCreatedAt(now);
        jobScheduled.setUpdatedAt(now);
        jobScheduled.setCreatorUserId(userId);
        jobScheduled.setExecutorUuid(jobExecutor.getUniqueId());
        jobScheduled.setOrgId(orgId);
        jobScheduled.setExecutorUuid(jobExecutor.getUniqueId());
        jobScheduled.setExecutorName(jobExecutor.getName());
        jobScheduled.setExecutorType(jobExecutor.getType());
        jobScheduled.setExecutorAddress(jobExecutor.getAddress());
        jobScheduled.setExecutorCreateTime(jobExecutor.getCreateTime());
        jobScheduled.setExecutorLastHeartbeat(jobExecutor.getLastHeartbeat());
        if (1 == jobScheduled.getStatus()) {
            jobScheduled.setNextTriggerTime(CronUtils.getNextTriggerTime(jobScheduled.getCronExpression(), timeZone, new Date(), null));
            jobScheduled.setLastHeartbeat(now);
        }
        jobScheduledRepository.insert(jobScheduled);
        if (1 == jobScheduled.getStatus()) {
            jobScheduleHelper.scheduleJobImmediately(jobScheduled);
        }

        addOrUpdatePostHandle(jobScheduled);

        return ResponseResult.success();
    }


    @Override
    public ResponseResult handleOne(JobScheduledHandleOneRequest request) {
        JobScheduled jobScheduled = jobScheduledRepository.selectById(request.getJobId());
        if (Objects.isNull(jobScheduled)) {
            return ResponseResult.error("任务不存在");
        }
        if (JobScheduledTypeEnum.AUTO_REGISTER.getCode().equals(jobScheduled.getJobType())) {
            if (StringUtils.isNotEmpty(request.getParams())) {
                jobScheduled.setJobParams(request.getParams());
            }
        } else if (JobScheduledTypeEnum.MANUAL_REGISTER.getCode().equals(jobScheduled.getJobType())) {
            if (StringUtils.isNotEmpty(request.getInitParams())) {
                jobScheduled.setInitParams(request.getInitParams());
            }
            if (StringUtils.isNotEmpty(request.getPreParams())) {
                jobScheduled.setPreParams(request.getPreParams());
            }
            if (StringUtils.isNotEmpty(request.getProcessParams())) {
                jobScheduled.setProcessParams(request.getProcessParams());
            }
            if (StringUtils.isNotEmpty(request.getPostParams())) {
                jobScheduled.setPostParams(request.getPostParams());
            }
            if (StringUtils.isNotEmpty(request.getKillParams())) {
                jobScheduled.setKillParams(request.getKillParams());
            }
        }
        jobScheduleAsyncHelper.triggerJobs(Arrays.asList(jobScheduled));
        return ResponseResult.success();
    }

    @Override
    @Transactional
    public ResponseResult update(JobScheduledAddOrUpdateRequest request) {
        JobExecutor jobExecutor = jobExecutorRepository.selectById(request.getExecutorId());
        if (Objects.isNull(jobExecutor)) {
            return ResponseResult.error("执行器不存在");
        }

        ResponseResult checkResult = prevCheck(request, jobExecutor);
        if (!checkResult.isSuccess()) {
            return checkResult;
        }

        LocalDateTime now = LocalDateTime.now();
        JobScheduled jobScheduled = BeanUtil.copyProperties(request, JobScheduled.class);

        JobScheduled dbJobScheduled = jobScheduledRepository.selectById(request.getId());
        if (Objects.isNull(dbJobScheduled)) {
            return ResponseResult.error("任务不存在");
        }

        if (!request.getCode().equals(dbJobScheduled.getCode())) {
            JobScheduledQuery query = new JobScheduledQuery();
            query.setProjectId(request.getProjectId());
            query.setExecutorId(jobExecutor.getId());
            query.setCode(request.getCode());

            if (Objects.nonNull(jobScheduledRepository.selectOne(query))) {
                return ResponseResult.error("任务编码【{}】在项目中已存在", request.getCode());
            }
        }

        jobScheduled.setUpdatedAt(now);
        jobScheduled.setExecutorUuid(jobExecutor.getUniqueId());
        jobScheduled.setExecutorName(jobExecutor.getName());
        jobScheduled.setExecutorType(jobExecutor.getType());
        jobScheduled.setExecutorAddress(jobExecutor.getAddress());
        jobScheduled.setExecutorCreateTime(jobExecutor.getCreateTime());
        jobScheduled.setExecutorLastHeartbeat(jobExecutor.getLastHeartbeat());
        if (dbJobScheduled.getCronExpression().equals(request.getCronExpression())) {
            // cron表达式没修改
            if (!dbJobScheduled.getStatus().equals(jobScheduled.getStatus())) {
                // 状态修改了
                if (1 == jobScheduled.getStatus()) {
                    // 从禁用 -> 启用
                    jobScheduled.setNextTriggerTime(CronUtils.getNextTriggerTime(jobScheduled.getCronExpression(), timeZone, new Date(), null));
                    jobScheduled.setLastHeartbeat(now);
                    jobScheduleHelper.scheduleJobImmediately(jobScheduled);
                } else {
                    // 从启用 -> 禁用  删除任务列表中的任务
                    jobScheduleHelper.removeJob(jobScheduled.getId());
                }
            }
        } else {
            // cron表达式修改了
            if (1 == jobScheduled.getStatus()) {
                // 启用  闲删除对应的任务 再重新计算
                jobScheduleHelper.removeJob(jobScheduled.getId());
                jobScheduled.setNextTriggerTime(CronUtils.getNextTriggerTime(jobScheduled.getCronExpression(), timeZone, new Date(), null));
                jobScheduled.setLastHeartbeat(now);
                jobScheduleHelper.scheduleJobImmediately(jobScheduled);

            } else {
                // 禁用 ，删除任务列表中的任务
                jobScheduleHelper.removeJob(jobScheduled.getId());
            }
        }

        jobScheduledRepository.update(jobScheduled);

        addOrUpdatePostHandle(jobScheduled);

        return ResponseResult.success();
    }

    @Override
    public ResponseResult delete(Long id) {
        int ret = jobScheduledRepository.removeByIds(Arrays.asList(id));
        if (ret <= 0) {
            return ResponseResult.error("任务删除失败");
        }
        jobScheduleHelper.removeJob(id);
        return ResponseResult.success();
    }

    private ResponseResult prevCheck(JobScheduledAddOrUpdateRequest request, JobExecutor jobExecutor) {
        if (!CronUtils.isValidCron(request.getCronExpression())) {
            // 校验cron合法性
            return ResponseResult.error("cron表达式不合法");
        }
        if (JobScheduledTypeEnum.GULE.getCode().equals(request.getJobType())) {
            ResponseResult glueCheckResult = null;
            // 校验glue
            if (JobScheduledGlueTypeEnum.LAZY.getCode().equals(request.getGlueType())) {
                glueCheckResult = lazyGlueHandler.check(request.getGlueSource(), jobExecutor.getAddress());
            } else if (JobScheduledGlueTypeEnum.EAGER.getCode().equals(request.getGlueType())) {
                glueCheckResult = eagerGlueHandler.check(request.getGlueSource(), jobExecutor.getAddress());
            }
            return glueCheckResult;
        }
        if (StringUtils.isNotEmpty(request.getChildrenId())) {
            List<Long> childrenIdList = Arrays.stream(request.getChildrenId().split(","))
                    .map(Long::parseLong).collect(Collectors.toList());
            if (childrenIdList.contains(request.getId())) {
                return ResponseResult.error("子任务不能包含自身");
            }
            JobScheduledQuery jobScheduledQuery = new JobScheduledQuery();
            jobScheduledQuery.setIdList(childrenIdList);
            List<JobScheduled> jobScheduleds = jobScheduledRepository.selectList(jobScheduledQuery);
            if (jobScheduleds.size() != childrenIdList.size()) {
                childrenIdList.removeAll(jobScheduleds.stream().map(jobScheduled -> jobScheduled.getId()).collect(Collectors.toList()));
                return ResponseResult.error("子任务不存在：【{}】", childrenIdList.toString());
            }
        }

        return ResponseResult.success();
    }


    private void addOrUpdatePostHandle(JobScheduled jobScheduled) {
        // glue模式
        if (JobScheduledTypeEnum.GULE.getCode().equals(jobScheduled.getJobType())) {
            ResponseResult glueResult = null;
            if (JobScheduledGlueTypeEnum.LAZY.getCode().equals(jobScheduled.getGlueType())) {
                glueResult = lazyGlueHandler.compile(jobScheduled);
            } else if (JobScheduledGlueTypeEnum.EAGER.getCode().equals(jobScheduled.getGlueType())) {
                glueResult = eagerGlueHandler.compile(jobScheduled);
            } else {
                glueResult = ResponseResult.error("不支持的glue类型");
            }

            if (!glueResult.isSuccess()) {
                throw new BizException(glueResult.getMessage());
            }
        }
    }
}
