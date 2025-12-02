package com.fkl.tasklet.job.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.Query;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.common.enums.JobExecutorTypeEnum;
import com.fkl.tasklet.job.domain.entity.JobExecutor;
import com.fkl.tasklet.job.domain.query.JobExecutorQuery;
import com.fkl.tasklet.job.domain.repository.JobExecutorRepository;
import com.fkl.tasklet.job.infrastructure.mapper.JobExecutorMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class JobExecutorRepositoryImpl implements JobExecutorRepository {
    @Resource
    private JobExecutorMapper jobExecutorMapper;

    @Override
    public JobExecutor selectByUniqueId(String uniqueId) {
        JobExecutorQuery query = new JobExecutorQuery();
        query.setUniqueId(uniqueId);
        return selectOne(query);
    }

    @Override
    public void saveOrUpdate(JobExecutor jobExecutor) {
        if(Objects.nonNull(jobExecutor)){
            jobExecutor.setOrgId(CurrentUser.getOrganizationId());
        }
        jobExecutorMapper.insertOrUpdate(jobExecutor);
    }

    @Override
    public List<JobExecutor> selectByIds(List<Long> idList) {
        if (CollectionUtils.isEmpty(idList)) {
            return new ArrayList<>();
        }
        JobExecutorQuery query = new JobExecutorQuery();
        query.setIdList(idList);
        return selectList(query);
    }

    @Override
    public void removeByUniqueId(String uniqueId) {
        JobExecutorQuery query = new JobExecutorQuery();
        query.setUniqueId(uniqueId);
        LambdaQueryWrapper<JobExecutor> queryWrapper = buildLambdaQueryWrapper(query);
        jobExecutorMapper.delete(queryWrapper);
    }

    @Override
    public List<JobExecutor> selectAutoRegisteredJobsWithLastHeartbeatBefore(LocalDateTime timeoutThreshold) {
        JobExecutorQuery query = new JobExecutorQuery();
        query.setType(JobExecutorTypeEnum.AUTO_REGISTER.getCode());
        query.setLastHeartbeatEnd(timeoutThreshold);
        return selectList(query);
    }

    @Override
    public void removeByIds(List<Long> idList) {
        if (CollectionUtils.isEmpty(idList)) {
            return;
        }
        JobExecutorQuery query = new JobExecutorQuery();
        query.setIdList(idList);
        LambdaQueryWrapper<JobExecutor> queryWrapper = buildLambdaQueryWrapper(query);
        jobExecutorMapper.delete(queryWrapper);
    }

    @Override
    public PageResponse<JobExecutor> page(JobExecutorQuery query, Long pageSize, Long pageNum) {
        PageResponse<JobExecutor> response = new PageResponse();
        if (Objects.isNull(pageSize) || Objects.isNull(pageNum)) {
            LambdaQueryWrapper<JobExecutor> queryWrapper = buildLambdaQueryWrapper(query);
            List<JobExecutor> jobExecutors = jobExecutorMapper.selectList(queryWrapper);
            response.setTotal(0L);
            response.setPageNum(0L);
            response.setPageSize(0L);
            response.setDataList(jobExecutors);
        } else {
            LambdaQueryWrapper<JobExecutor> queryWrapper = buildLambdaQueryWrapper(query);
            Page page = new Page<>(pageNum, pageSize);
            page = jobExecutorMapper.selectPage(page, queryWrapper);
            response.setTotal(page.getTotal());
            response.setPageNum(page.getCurrent());
            response.setPageSize(page.getSize());
            response.setDataList(page.getRecords());
        }
        return response;
    }

    @Override
    public JobExecutor selectById(Long executorId) {
        JobExecutorQuery query = new JobExecutorQuery();
        query.setId(executorId);
        return selectOne(query);
    }

    @Override
    public List<JobExecutor> selectByUniqueIdList(List<String> executorUuidList) {
        if (CollectionUtils.isEmpty(executorUuidList)) {
            return new ArrayList<>();
        }
        JobExecutorQuery query = new JobExecutorQuery();
        query.setUniqueIdList(executorUuidList);
        return selectList(query);
    }

    @Override
    public JobExecutor selectOne(JobExecutorQuery query) {
        LambdaQueryWrapper<JobExecutor> queryWrapper = buildLambdaQueryWrapper(query);
        queryWrapper.last("LIMIT 1");
        return jobExecutorMapper.selectOne(queryWrapper);
    }

    @Override
    public List<JobExecutor> selectList(JobExecutorQuery query) {
        LambdaQueryWrapper<JobExecutor> queryWrapper = buildLambdaQueryWrapper(query);
        return jobExecutorMapper.selectList(queryWrapper);
    }

    private LambdaQueryWrapper<JobExecutor> buildLambdaQueryWrapper(JobExecutorQuery query) {
        LambdaQueryWrapper<JobExecutor> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(Objects.nonNull(CurrentUser.getOrganizationId()),JobExecutor::getOrgId, CurrentUser.getOrganizationId())
                .eq(Objects.nonNull(query.getId()), JobExecutor::getId, query.getId())
                .in(CollectionUtils.isNotEmpty(query.getIdList()), JobExecutor::getId, query.getIdList())
                .eq(StringUtils.isNotEmpty(query.getUniqueId()), JobExecutor::getUniqueId, query.getUniqueId())
                .in(CollectionUtils.isNotEmpty(query.getUniqueIdList()), JobExecutor::getUniqueId, query.getUniqueIdList())
                .like(StringUtils.isNotEmpty(query.getName()), JobExecutor::getName, query.getName())
                .eq(Objects.nonNull(query.getType()), JobExecutor::getType, query.getType())
                .ge(Objects.nonNull(query.getLastHeartbeatStart()), JobExecutor::getLastHeartbeat, query.getLastHeartbeatStart())
                .le(Objects.nonNull(query.getLastHeartbeatEnd()), JobExecutor::getLastHeartbeat, query.getLastHeartbeatEnd());
        return queryWrapper;
    }
}
