package com.fkl.tasklet.job.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.common.enums.JobScheduledTypeEnum;
import com.fkl.tasklet.job.domain.entity.JobExecutor;
import com.fkl.tasklet.job.domain.entity.JobScheduled;
import com.fkl.tasklet.job.domain.query.JobScheduledQuery;
import com.fkl.tasklet.job.domain.repository.JobExecutorRepository;
import com.fkl.tasklet.job.domain.repository.JobScheduledRepository;
import com.fkl.tasklet.job.infrastructure.mapper.JobScheduleMapper;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class JobScheduledRepositoryImpl implements JobScheduledRepository {
    @Resource
    private JobScheduleMapper jobScheduleMapper;
    @Resource
    private JobExecutorRepository jobExecutorRepository;

    @Override
    public void saveIfNotExist(List<JobScheduled> dataList) {
        jobScheduleMapper.saveIfNotExist(dataList);
    }

    @Override
    public List<JobScheduled> selectByExecutorUuid(String executorUUID) {
        return jobScheduleMapper.selectByExecutorUuid(executorUUID);
    }

    @Override
    public void saveOrUpdate(List<JobScheduled> jobScheduleds) {
        jobScheduleMapper.insertOrUpdate(jobScheduleds);
    }

    @Override
    public void removeByExecutorUuid(String executorUUID) {
        jobScheduleMapper.removeByExecutorUuid(executorUUID);
    }

    @Override
    public int removeByIds(List<Long> jobIds) {
        LambdaQueryWrapper<JobScheduled> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(JobScheduled::getId, jobIds);
        return jobScheduleMapper.delete(queryWrapper);
    }

    @Override
    public List<JobScheduled> selectAutoRegisteredJobsWithLastHeartbeatBefore(LocalDateTime timeoutThreshold) {
        JobScheduledQuery query = new JobScheduledQuery();
        query.setLastHeartbeatEnd(timeoutThreshold);
        query.setJobType(JobScheduledTypeEnum.AUTO_REGISTER.getCode());
        List<JobScheduled> jobScheduleds = selectList(query);
        return jobScheduleds;
    }

    @Override
    public Long countByExecutorUuidAndProjectId(String executorUuid, Long projectId) {
        return jobScheduleMapper.countByExecutorUuidAndProjectId(executorUuid, projectId);
    }

    @Override
    public List<JobScheduled> selectByRange(long startTime, long endTime) {
        JobScheduledQuery query = new JobScheduledQuery();
        query.setNextTriggerTimeStart(startTime);
        query.setNextTriggerTimeEnd(endTime);
        List<JobScheduled> jobScheduleds = selectList(query);
        return jobScheduleds;
    }

    @Override
    public PageResponse<JobScheduled> page(JobScheduledQuery query, Long pageNum, Long pageSize) {
        Page<JobScheduled> page = new Page<>();
        page.setCurrent(pageNum);
        page.setSize(pageSize);
        LambdaQueryWrapper<JobScheduled> queryWrapper = buildLambdaQuery(query);
        page = jobScheduleMapper.selectPage(page, queryWrapper);
        PageResponse<JobScheduled> result = new PageResponse<>();

        List<JobScheduled> jobScheduleds = page.getRecords();
        fillExecutorInfo(jobScheduleds);
        result.setDataList(jobScheduleds);
        result.setTotal(page.getTotal());
        result.setPageNum(page.getPages());
        result.setPageSize(page.getSize());
        return result;
    }

    @Override
    public JobScheduled selectById(Long id) {
        JobScheduledQuery query = new JobScheduledQuery();
        query.setId(id);
        JobScheduled jobScheduled = selectOne(query);
        return jobScheduled;
    }

    @Override
    public List<JobScheduled> selectByTriggerTimeLeNow(Date now) {
        long time = now.getTime();
        JobScheduledQuery query = new JobScheduledQuery();
        query.setStatus(1);
        query.setNextTriggerTimeEnd(time);
        List<JobScheduled> jobScheduleds = selectList(query);
        return jobScheduleds;
    }

    @Override
    public void update(JobScheduled jobScheduled) {
        jobScheduleMapper.updateById(jobScheduled);
    }

    @Override
    public JobScheduled selectOne(JobScheduledQuery query) {
        LambdaQueryWrapper<JobScheduled> queryWrapper = buildLambdaQuery(query);
        queryWrapper.last("LIMIT 1");
        JobScheduled jobScheduled = jobScheduleMapper.selectOne(queryWrapper);
        if (Objects.isNull(jobScheduled)) {
            return null;
        }
        List<JobScheduled> dataList = Arrays.asList(jobScheduled);
        fillExecutorInfo(dataList);
        return dataList.get(0);
    }

    @Override
    public void insert(JobScheduled jobScheduled) {
        jobScheduleMapper.insert(jobScheduled);
    }

    @Override
    public List<JobScheduled> selectList(JobScheduledQuery scheduleQuery) {
        LambdaQueryWrapper<JobScheduled> queryWrapper = buildLambdaQuery(scheduleQuery);
        List<JobScheduled> jobScheduleds = jobScheduleMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(jobScheduleds)) {
            return new ArrayList<>();
        }
        fillExecutorInfo(jobScheduleds);
        return jobScheduleds;
    }

    private void fillExecutorInfo(List<JobScheduled> jobScheduleds) {
        if (CollectionUtils.isEmpty(jobScheduleds)) {
            return;
        }
        Map<Long, JobExecutor> executorMap = jobExecutorRepository.selectByIds(jobScheduleds.stream()
                        .map(JobScheduled::getExecutorId).distinct().toList()).stream()
                .collect(Collectors.toMap(key -> key.getId(), value -> value));
        jobScheduleds.forEach(x -> {
            JobExecutor jobExecutor = executorMap.get(x.getExecutorId());
            if (Objects.nonNull(jobExecutor)) {
                x.setExecutorUuid(jobExecutor.getUniqueId());
                x.setExecutorName(jobExecutor.getName());
                x.setExecutorType(jobExecutor.getType());
                x.setExecutorAddress(jobExecutor.getAddress());
                x.setExecutorCreateTime(jobExecutor.getCreateTime());
                x.setExecutorLastHeartbeat(jobExecutor.getLastHeartbeat());
            }
        });
    }

    private LambdaQueryWrapper<JobScheduled> buildLambdaQuery(JobScheduledQuery query) {
        LambdaQueryWrapper<JobScheduled> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(Objects.nonNull(CurrentUser.getOrganizationId()), JobScheduled::getOrgId, CurrentUser.getOrganizationId())
                .eq(Objects.nonNull(query.getId()), JobScheduled::getId, query.getId())
                .in(!CollectionUtils.isEmpty(query.getIdList()), JobScheduled::getId, query.getIdList())
                .eq(Objects.nonNull(query.getProjectId()), JobScheduled::getProjectId, query.getProjectId())
                .eq(Objects.nonNull(query.getExecutorId()), JobScheduled::getExecutorId, query.getExecutorId())
                .eq(StringUtils.isNotEmpty(query.getName()), JobScheduled::getName, query.getName())
                .eq(StringUtils.isNotEmpty(query.getCode()), JobScheduled::getCode, query.getCode())
                .eq(Objects.nonNull(query.getStatus()), JobScheduled::getStatus, query.getStatus())
                .eq(Objects.nonNull(query.getCreatorUserId()), JobScheduled::getCreatorUserId, query.getCreatorUserId())
                .eq(Objects.nonNull(query.getOrgId()), JobScheduled::getOrgId, query.getOrgId())
                .eq(Objects.nonNull(query.getJobType()), JobScheduled::getJobType, query.getJobType())
                .ge(Objects.nonNull(query.getCreatedAtStart()), JobScheduled::getCreatedAt, query.getCreatedAtStart())
                .le(Objects.nonNull(query.getCreatedAtEnd()), JobScheduled::getCreatedAt, query.getCreatedAtEnd())
                .ge(Objects.nonNull(query.getUpdatedAtStart()), JobScheduled::getUpdatedAt, query.getUpdatedAtStart())
                .le(Objects.nonNull(query.getUpdatedAtEnd()), JobScheduled::getUpdatedAt, query.getUpdatedAtEnd())
                .ge(Objects.nonNull(query.getLastHeartbeatStart()), JobScheduled::getLastHeartbeat, query.getLastHeartbeatStart())
                .le(Objects.nonNull(query.getLastHeartbeatEnd()), JobScheduled::getLastHeartbeat, query.getLastHeartbeatEnd())
                .ge(Objects.nonNull(query.getNextTriggerTimeStart()), JobScheduled::getNextTriggerTime, query.getNextTriggerTimeStart())
                .le(Objects.nonNull(query.getNextTriggerTimeEnd()), JobScheduled::getNextTriggerTime, query.getNextTriggerTimeEnd())
                .in(!CollectionUtils.isEmpty(query.getProjectIds()), JobScheduled::getProjectId, query.getProjectIds());
        return queryWrapper;
    }

}
