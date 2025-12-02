package com.fkl.tasklet.job.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.job.domain.entity.JobHandler;
import com.fkl.tasklet.job.domain.query.JobHandlerQuery;
import com.fkl.tasklet.job.domain.repository.JobHandlerRepository;
import com.fkl.tasklet.job.infrastructure.mapper.JobHandlerMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Component
public class JobHandlerRepositoryImpl implements JobHandlerRepository {
    @Resource
    private JobHandlerMapper jobHandlerMapper;

    @Override
    public void insertBatch(List<JobHandler> dataList) {
        if (CollectionUtils.isNotEmpty(dataList)) {
            jobHandlerMapper.insertBatch(dataList);
        }
    }

    @Override
    public JobHandler selectByUniqueId(String uniqueId) {
        LambdaQueryWrapper<JobHandler> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(JobHandler::getUniqueId, uniqueId).eq(JobHandler::getDeleted, false).last("LIMIT 1");
        return jobHandlerMapper.selectOne(queryWrapper);
    }

    @Override
    public void update(JobHandler jobHandler) {
        jobHandlerMapper.updateById(jobHandler);
    }

    @Override
    public void insertData(JobHandler jobHandler) {
        jobHandlerMapper.insert(jobHandler);
    }

    @Override
    public void saveOrUpdate(JobHandler jobHandler) {
        jobHandlerMapper.insertOrUpdate(jobHandler);
    }

    @Override
    public JobHandler selectJobLastData(Long jobId) {
        LambdaQueryWrapper<JobHandler> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(JobHandler::getJobId, jobId).eq(JobHandler::getDeleted, false).orderByDesc(JobHandler::getStartTime).last("LIMIT 1");
        return jobHandlerMapper.selectOne(queryWrapper);
    }

    @Override
    public PageResponse<JobHandler> selectPage(JobHandlerQuery query, Integer pageNum, Integer pageSize) {
        Page<JobHandler> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<JobHandler> queryWrapper = buildLambdaQueryWrapper(query);
        page = jobHandlerMapper.selectPage(page, queryWrapper);
        PageResponse<JobHandler> pageResponse = new PageResponse<>();
        pageResponse.setDataList(page.getRecords());
        pageResponse.setTotal(page.getTotal());
        pageResponse.setPageNum(page.getCurrent());
        pageResponse.setPageSize(page.getSize());
        return pageResponse;
    }

    @Override
    public List<JobHandler> selectList(JobHandlerQuery query) {
        LambdaQueryWrapper<JobHandler> queryWrapper = buildLambdaQueryWrapper(query);
        return jobHandlerMapper.selectList(queryWrapper);
    }

    @Override
    public Long selectTotal(JobHandlerQuery query) {
        LambdaQueryWrapper<JobHandler> queryWrapper = buildLambdaQueryWrapper(query);
        return jobHandlerMapper.selectCount(queryWrapper);
    }


    private LambdaQueryWrapper<JobHandler> buildLambdaQueryWrapper(JobHandlerQuery query) {
        LambdaQueryWrapper<JobHandler> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(Objects.nonNull(CurrentUser.getOrganizationId()), JobHandler::getOrgId, CurrentUser.getOrganizationId())
                .eq(JobHandler::getDeleted, false)
                .orderByDesc(JobHandler::getTriggerTime);
        if (Objects.nonNull(query.getIdList()) && CollectionUtils.isEmpty(query.getIdList())) {
            queryWrapper.eq(JobHandler::getJobId, -1);
        }
        if (Objects.nonNull(query.getJobIdList()) && CollectionUtils.isEmpty(query.getJobIdList())) {
            queryWrapper.eq(JobHandler::getJobId, -1);
        }
        if (Objects.nonNull(query)) {
            queryWrapper
                    .in(CollectionUtils.isNotEmpty(query.getIdList()), JobHandler::getId, query.getIdList())
                    .in(CollectionUtils.isNotEmpty(query.getJobIdList()), JobHandler::getJobId, query.getJobIdList())
                    .in(CollectionUtils.isNotEmpty(query.getExecutorUuid()), JobHandler::getExecutorUuid, query.getExecutorUuid())
                    .ge(Objects.nonNull(query.getStartTimeStart()), JobHandler::getStartTime, query.getStartTimeStart())
                    .le(Objects.nonNull(query.getStartTimeEnd()), JobHandler::getStartTime, query.getStartTimeEnd())
                    .ge(Objects.nonNull(query.getTriggerTimeStart()), JobHandler::getTriggerTime, query.getTriggerTimeStart())
                    .le(Objects.nonNull(query.getTriggerTimeEnd()), JobHandler::getTriggerTime, query.getTriggerTimeEnd())
                    .eq(Objects.nonNull(query.getStatus()), JobHandler::getStatus, query.getStatus());
        }

        return queryWrapper;
    }
}
