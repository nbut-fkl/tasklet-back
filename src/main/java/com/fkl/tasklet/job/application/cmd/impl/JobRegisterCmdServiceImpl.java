package com.fkl.tasklet.job.application.cmd.impl;

import com.fkl.tasklet.auth.domain.entity.AuthUser;
import com.fkl.tasklet.common.enums.JobExecutorTypeEnum;
import com.fkl.tasklet.common.enums.JobScheduledTypeEnum;
import com.fkl.tasklet.common.exception.BizException;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.common.utils.CronUtils;
import com.fkl.tasklet.job.api.request.JobRegisterHandleRequest;
import com.fkl.tasklet.job.api.request.JobUnRegisterHandleRequest;
import com.fkl.tasklet.job.api.request.TaskletJobDto;
import com.fkl.tasklet.job.application.cmd.JobRegisterCmdService;
import com.fkl.tasklet.job.application.service.JobCoreUtils;
import com.fkl.tasklet.job.application.service.JobScheduleHelper;
import com.fkl.tasklet.job.domain.entity.JobExecutor;
import com.fkl.tasklet.job.domain.entity.JobProject;
import com.fkl.tasklet.job.domain.entity.JobProjectGroup;
import com.fkl.tasklet.job.domain.entity.JobScheduled;
import com.fkl.tasklet.job.domain.repository.JobExecutorRepository;
import com.fkl.tasklet.job.domain.repository.JobProjectGroupsRepository;
import com.fkl.tasklet.job.domain.repository.JobProjectsRepository;
import com.fkl.tasklet.job.domain.repository.JobScheduledRepository;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class JobRegisterCmdServiceImpl implements JobRegisterCmdService {
    @Resource
    private JobProjectGroupsRepository jobProjectGroupsRepository;
    @Resource
    private JobProjectsRepository jobProjectsRepository;
    @Resource
    private JobScheduledRepository jobScheduledRepository;
    @Resource
    private JobCoreUtils jobCoreUtils;
    @Value("${tasklet.time-zone:Asia/Shanghai}")
    private String timeZone;
    @Resource
    private JobScheduleHelper jobScheduleHelper;
    @Resource
    private JobExecutorRepository jobExecutorRepository;

    @Override
    @Transactional
    public ResponseResult handle(JobRegisterHandleRequest request) {
        LocalDateTime now = LocalDateTime.now();
        // 1.校验用户
        AuthUser user = jobCoreUtils.checkUser(request.getUsername(), request.getPassword(), request.getExecutorUuid());
        if (Objects.isNull(user)) {
            return ResponseResult.error("tasklet用户认证失败");
        }
        List<TaskletJobDto> taskletJobs = request.getTaskletJobs();
        taskletJobs.forEach(x -> {
            if (StringUtils.isEmpty(x.getGroup())) {
                x.setGroup("default");
            }
            if (StringUtils.isEmpty(x.getProject())) {
                x.setProject(request.getAppName());
            }
            if (StringUtils.isEmpty(x.getValue())) {
                throw new BizException("任务名称不能为空");
            }
            if (StringUtils.isEmpty(x.getCron())) {
                throw new BizException("任务cron不能为空");
            }
        });
        // 2.保存项目组
        Map<String, List<TaskletJobDto>> groupMap = taskletJobs.stream().collect(Collectors.groupingBy(TaskletJobDto::getGroup));
        Set<String> groupCodeList = groupMap.keySet();
        List<JobProjectGroup> jobProjectGroupInsertList = groupCodeList.stream().map(groupCode -> {
            JobProjectGroup jobProjectGroup = new JobProjectGroup();
            jobProjectGroup.setOrgId(user.getOrgId());
            jobProjectGroup.setExecutorUuid(request.getExecutorUuid());
            jobProjectGroup.setName(groupCode);
            jobProjectGroup.setCode(groupCode);
            jobProjectGroup.setDescription("tasklet自动注册创建");
            jobProjectGroup.setCreatorUserId(user.getId());
            jobProjectGroup.setCreatedAt(now);
            jobProjectGroup.setUpdatedAt(now);
            return jobProjectGroup;
        }).collect(Collectors.toList());
        jobProjectGroupsRepository.saveIfNotExist(jobProjectGroupInsertList);
        // 3.保存项目
        List<JobProjectGroup> jobProjectGroups = jobProjectGroupsRepository.selectByExecutorUuid(request.getExecutorUuid());
        // executor_uuid 是再组织内部的所以code分组是唯一的
        Map<String, JobProjectGroup> jobProjectGroupMap = jobProjectGroups.stream()
                .collect(Collectors.toMap(key -> key.getCode(), value -> value));
        Map<Long, JobProjectGroup> jobProjectGroupIdMap = jobProjectGroups.stream()
                .collect(Collectors.toMap(key -> key.getId(), value -> value));
        List<JobProject> jobProjectInsertList = new ArrayList<>();
        groupMap.forEach((key, value) -> {
            JobProjectGroup jobProjectGroup = jobProjectGroupMap.get(key);
            Map<String, List<TaskletJobDto>> projectMap = value.stream().collect(Collectors.groupingBy(TaskletJobDto::getProject));
            jobProjectInsertList.addAll(projectMap.keySet().stream().map(projectCode -> {
                JobProject jobProject = new JobProject();
                jobProject.setOrgId(user.getOrgId());
                jobProject.setExecutorUuid(request.getExecutorUuid());
                jobProject.setProjectGroupId(jobProjectGroup.getId());
                jobProject.setName(projectCode);
                jobProject.setCode(projectCode);
                jobProject.setDescription("tasklet自动注册创建");
                jobProject.setCreatorUserId(user.getId());
                jobProject.setCreatedAt(now);
                jobProject.setUpdatedAt(now);
                return jobProject;
            }).collect(Collectors.toList()));
        });
        jobProjectsRepository.saveIfNotExist(jobProjectInsertList);
        // 4.保存任务
        List<JobProject> jobProjects = jobProjectsRepository.selectByExecutorUuid(request.getExecutorUuid());
        Map<Long, JobProject> jobProjectIdMap = jobProjects.stream().collect(Collectors.toMap(key -> key.getId(), value -> value));
        List<JobScheduled> jobScheduleds = jobScheduledRepository.selectByExecutorUuid(request.getExecutorUuid());
        Map<String, TaskletJobDto> taskletJobDtoMap = taskletJobs.stream().collect(Collectors.toMap(key -> {
            return key.getGroup() + "_" + key.getProject() + "_" + key.getValue();
        }, value -> value));
        List<String> addedJobScheduledCodeList = new ArrayList<>();
        List<Long> removeScheduledIdList = new ArrayList<>();
        jobScheduleds.forEach(x -> {
            JobProject jobProject = jobProjectIdMap.get(x.getProjectId());
            JobProjectGroup jobProjectGroup = jobProjectGroupIdMap.get(jobProject.getProjectGroupId());
            String jobScheduledCode = jobProjectGroup.getCode() + "_" + jobProject.getCode() + "_" + x.getCode();
            TaskletJobDto taskletJobDto = taskletJobDtoMap.get(jobScheduledCode);
            if (Objects.nonNull(taskletJobDto)) {
                x.setName(taskletJobDto.getValue());
                x.setCode(taskletJobDto.getValue());
                x.setCronExpression(taskletJobDto.getCron());
                x.setLastHeartbeat(now);
                addedJobScheduledCodeList.add(jobScheduledCode);
            } else {
                removeScheduledIdList.add(x.getId());
            }
        });
        // 注册执行器
        JobExecutor jobExecutor = jobExecutorRepository.selectByUniqueId(request.getExecutorUuid());
        if (Objects.isNull(jobExecutor)) {
            jobExecutor = JobExecutor.builder()
                    .orgId(user.getOrgId())
                    .uniqueId(request.getExecutorUuid())
                    .name(request.getAppName())
                    .type(JobExecutorTypeEnum.AUTO_REGISTER.getCode())
                    .address(request.getExecutorAddress())
                    .createTime(now)
                    .lastHeartbeat(now)
                    .build();
        } else {
            jobExecutor.setLastHeartbeat(LocalDateTime.now());
        }
        jobExecutorRepository.saveOrUpdate(jobExecutor);

        // 项目组id+项目code是唯一的(在执行器内部)
        Map<String, JobProject> jobProjectMap = jobProjects.stream().collect(Collectors.toMap(key -> {
            return key.getProjectGroupId() + "_" + key.getCode();
        }, value -> value));
        JobExecutor finalJobExecutor = jobExecutor;
        List<JobScheduled> addJobList = taskletJobs.stream().filter(x -> {
            return !addedJobScheduledCodeList.contains(x.getGroup() + "_" + x.getProject() + "_" + x.getValue());
        }).map(x -> {
            JobProjectGroup group = jobProjectGroupMap.get(x.getGroup());
            if (group == null) {
                throw new IllegalStateException("项目组不存在: " + x.getGroup());
            }

            JobProject project = jobProjectMap.get(group.getId() + "_" + x.getProject());
            if (project == null) {
                throw new IllegalStateException("项目不存在: group=" + x.getGroup() + ", project=" + x.getProject());
            }

            return JobScheduled.builder()
                    .projectId(project.getId())
                    .executorId(finalJobExecutor.getId())
                    .name(x.getValue())
                    .code(x.getValue())
                    .cronExpression(x.getCron())
                    .status(1)
                    .creatorUserId(user.getId())
                    .orgId(user.getOrgId())
                    .createdAt(now)
                    .updatedAt(now)
                    .jobType(JobScheduledTypeEnum.AUTO_REGISTER.getCode())
                    .lastHeartbeat(now)
                    .nextTriggerTime(CronUtils.getNextTriggerTime(x.getCron(), timeZone, new Date(), null))
                    .build();
        }).collect(Collectors.toList());
        jobScheduleds.addAll(addJobList);
        jobScheduledRepository.saveOrUpdate(jobScheduleds);
        if (!CollectionUtils.isEmpty(removeScheduledIdList)) {
            jobScheduledRepository.removeByIds(removeScheduledIdList);
        }
        for (JobScheduled jobScheduled : addJobList) {
            // 新增的任务进行慢线程全部查询
            jobScheduleHelper.scheduleJobImmediately(jobScheduled);
        }

        return ResponseResult.success();
    }

    @Override
    @Transactional
    public ResponseResult unregister(JobUnRegisterHandleRequest request) {
        // 1.校验用户
        AuthUser user = jobCoreUtils.checkUser(request.getUsername(), request.getPassword(), request.getExecutorUuid());
        if (Objects.isNull(user)) {
            return ResponseResult.error("tasklet用户认证失败");
        }

        // 2.清除tasklet对应的项目组、项目、任务
        jobProjectsRepository.removeByExecutorUuid(request.getExecutorUuid());
        jobProjectGroupsRepository.removeByExecutorUuid(request.getExecutorUuid());
        jobScheduledRepository.removeByExecutorUuid(request.getExecutorUuid());
        jobExecutorRepository.removeByUniqueId(request.getExecutorUuid());

        return ResponseResult.success();
    }
}
