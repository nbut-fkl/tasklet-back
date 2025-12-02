package com.fkl.tasklet.job.application.query.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.fkl.tasklet.auth.api.facade.AuthUserFacade;
import com.fkl.tasklet.auth.domain.entity.AuthUser;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.common.enums.JobStepEnum;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.dto.JobHandlerDto;
import com.fkl.tasklet.job.api.request.JobHandlerListRequest;
import com.fkl.tasklet.job.api.response.JobStatisticsResponse;
import com.fkl.tasklet.job.application.query.JobHandlerQueryService;
import com.fkl.tasklet.job.domain.entity.*;
import com.fkl.tasklet.job.domain.query.JobHandlerQuery;
import com.fkl.tasklet.job.domain.query.JobProjectGroupQuery;
import com.fkl.tasklet.job.domain.query.JobProjectsQuery;
import com.fkl.tasklet.job.domain.query.JobScheduledQuery;
import com.fkl.tasklet.job.domain.repository.*;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class JobHandlerQueryServiceImpl implements JobHandlerQueryService {
    @Resource
    private JobHandlerRepository jobHandlerRepository;
    @Resource
    private JobScheduledRepository jobScheduledRepository;
    @Resource
    private JobProjectsRepository jobProjectsRepository;
    @Resource
    private AuthUserFacade authUserFacade;
    @Resource
    private JobProjectGroupsRepository jobProjectGroupsRepository;
    @Resource
    private JobExecutorRepository jobExecutorRepository;

    @Override
    public ResponseResult list(JobHandlerListRequest request) {
        List<Long> idList = permissionCheck();
        JobHandlerQuery query = BeanUtil.copyProperties(request, JobHandlerQuery.class);
        query.setIdList(idList);

        if (Objects.nonNull(request.getJobId())) {
            query.setJobIdList(Arrays.asList(request.getJobId()));
        } else if (Objects.nonNull(request.getProjectId())) {
            JobScheduledQuery scheduleQuery = new JobScheduledQuery();
            scheduleQuery.setProjectId(request.getProjectId());
            List<JobScheduled> jobScheduleds = jobScheduledRepository.selectList(scheduleQuery);
            if (CollectionUtils.isNotEmpty(jobScheduleds)) {
                query.setJobIdList(jobScheduleds.stream().map(jobScheduled -> {
                    return jobScheduled.getId();
                }).collect(Collectors.toList()));
            } else {
                return ResponseResult.success(PageResponse.buildEmpty());
            }
        } else if (Objects.nonNull(request.getGroupId())) {
            JobProjectsQuery projectsQuery = new JobProjectsQuery();
            projectsQuery.setProjectGroupId(request.getGroupId());
            List<JobProject> jobProjects = jobProjectsRepository.selectList(projectsQuery);
            if (CollectionUtils.isNotEmpty(jobProjects)) {
                JobScheduledQuery scheduleQuery = new JobScheduledQuery();
                scheduleQuery.setProjectIds(jobProjects.stream().map(jobProject -> {
                    return jobProject.getId();
                }).collect(Collectors.toList()));
                List<JobScheduled> jobScheduleds = jobScheduledRepository.selectList(scheduleQuery);
                if (CollectionUtils.isNotEmpty(jobScheduleds)) {
                    query.setJobIdList(jobScheduleds.stream().map(jobScheduled -> {
                        return jobScheduled.getId();
                    }).collect(Collectors.toList()));
                } else {
                    return ResponseResult.success(PageResponse.buildEmpty());
                }
            } else {
                return ResponseResult.success(PageResponse.buildEmpty());
            }
        }

        PageResponse<JobHandler> pageResponse = jobHandlerRepository.selectPage(query, request.getPageNum(), request.getPageSize());
        PageResponse<JobHandlerDto> response = new PageResponse<>();
        response.setTotal(pageResponse.getTotal());
        response.setPageNum(pageResponse.getPageNum());
        response.setPageSize(pageResponse.getPageSize());
        List<JobHandlerDto> dtoList = toDto(pageResponse.getDataList());
        response.setDataList(dtoList);

        return ResponseResult.success(response);
    }

    @Override
    public ResponseResult<JobStatisticsResponse> getJobStatistics() {
        LocalDateTime startTime = LocalDate.now().atStartOfDay();
        LocalDateTime endTime = LocalDate.now().atTime(LocalTime.MAX);

        JobStatisticsResponse response = JobStatisticsResponse.builder()
                .taskHandleTotal(jobHandlerRepository.selectTotal(JobHandlerQuery.builder()
                        .startTimeStart(startTime)
                        .startTimeEnd(endTime)
                        .build()))
                .taskHandleSuccess(jobHandlerRepository.selectTotal(JobHandlerQuery.builder()
                        .startTimeStart(startTime)
                        .startTimeEnd(endTime)
                        .status(1)
                        .build()))
                .taskHandleFail(jobHandlerRepository.selectTotal(JobHandlerQuery.builder()
                        .startTimeStart(startTime)
                        .startTimeEnd(endTime)
                        .status(0)
                        .build()))
                .taskRunning(jobHandlerRepository.selectTotal(JobHandlerQuery.builder()
                        .startTimeStart(startTime)
                        .startTimeEnd(endTime)
                        .status(2)
                        .build()))
                .build();

        return ResponseResult.success(response);
    }

    private List<JobHandlerDto> toDto(List<JobHandler> dataList) {
        if (CollectionUtils.isEmpty(dataList)) {
            return new ArrayList<>();
        }

        // 准备数据
        List<Long> userIdList = dataList.stream().map(x -> {
            return x.getUserId();
        }).distinct().collect(Collectors.toList());
        List<Long> jobIdList = dataList.stream().map(x -> {
            return x.getJobId();
        }).distinct().collect(Collectors.toList());

        // 整合数据
        Map<Long, AuthUser> userMap = authUserFacade.selectByIds(userIdList).stream()
                .collect(Collectors.toMap(key -> key.getId(), value -> value));
        JobScheduledQuery scheduledQuery = new JobScheduledQuery();
        scheduledQuery.setIdList(jobIdList);
        List<JobScheduled> jobScheduleds = jobScheduledRepository.selectList(scheduledQuery);
        Map<Long, JobScheduled> jobScheduledMap = jobScheduleds.stream()
                .collect(Collectors.toMap(key -> key.getId(), value -> value));
        List<Long> projectIdList = jobScheduleds.stream().map(JobScheduled::getProjectId).distinct().collect(Collectors.toList());
        List<JobProject> jobProjects = jobProjectsRepository.selectByIds(projectIdList);
        Map<Long, JobProject> projectMap = jobProjects.stream().collect(Collectors.toMap(key -> key.getId(), value -> value));
        List<Long> groupIdList = jobProjects.stream().map(JobProject::getProjectGroupId).distinct().collect(Collectors.toList());
        JobProjectGroupQuery groupQuery = new JobProjectGroupQuery();
        groupQuery.setIdList(groupIdList);
        Map<Long, JobProjectGroup> groupMap = jobProjectGroupsRepository
                .selectList(groupQuery).stream().collect(Collectors.toMap(key -> key.getId(), value -> value));
        List<String> executorUuidList = dataList.stream().map(JobHandler::getExecutorUuid).distinct().collect(Collectors.toList());
        Map<String, JobExecutor> executorMap = jobExecutorRepository.selectByUniqueIdList(executorUuidList)
                .stream().collect(Collectors.toMap(key -> key.getUniqueId(), value -> value));

        return dataList.stream().map(data -> {
            JobHandlerDto dto = BeanUtil.copyProperties(data, JobHandlerDto.class);
            dto.setLastStep(JobStepEnum.getByCode(data.getLastStep()).getDesc());
            AuthUser user = userMap.get(data.getUserId());
            if (Objects.nonNull(user)) {
                dto.setUserName(user.getRealName());
            }
            JobScheduled jobScheduled = jobScheduledMap.get(data.getJobId());
            if (Objects.nonNull(jobScheduled)) {
                dto.setJobName(jobScheduled.getName());
                dto.setJobCode(jobScheduled.getCode());
                JobProject jobProject = projectMap.get(jobScheduled.getProjectId());
                if (Objects.nonNull(jobProject)) {
                    dto.setProjectName(jobProject.getName());
                    JobProjectGroup jobProjectGroup = groupMap.get(jobProject.getProjectGroupId());
                    if (Objects.nonNull(jobProjectGroup)) {
                        dto.setProjectGroupName(jobProjectGroup.getName());
                    }
                }
            }
            JobExecutor jobExecutor = executorMap.get(data.getExecutorUuid());
            if (Objects.nonNull(jobExecutor)) {
                dto.setExecutorName(jobExecutor.getName());
            }
            return dto;
        }).collect(Collectors.toList());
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
