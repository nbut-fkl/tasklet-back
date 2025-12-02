package com.fkl.tasklet.job.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.job.domain.entity.JobProjectGroup;
import com.fkl.tasklet.job.domain.query.JobProjectGroupQuery;
import com.fkl.tasklet.job.domain.repository.JobProjectGroupsRepository;
import com.fkl.tasklet.job.infrastructure.mapper.JobProjectGroupMapper;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class JobProjectGroupsRepositoryImpl implements JobProjectGroupsRepository {
    @Resource
    private JobProjectGroupMapper jobProjectGroupMapper;

    @Override
    public List<JobProjectGroup> selectByOrgId(Long orgId) {
        LambdaQueryWrapper<JobProjectGroup> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(JobProjectGroup::getOrgId, orgId);
        return jobProjectGroupMapper.selectList(queryWrapper);
    }

    @Override
    public void insertBatch(List<JobProjectGroup> dataList) {
        jobProjectGroupMapper.insert(dataList);
    }

    @Override
    public void saveIfNotExist(List<JobProjectGroup> dataList) {
        jobProjectGroupMapper.saveIfNotExist(dataList);
    }

    @Override
    public List<JobProjectGroup> selectByCode(List<String> groupCodeList, Long orgId) {
        if (CollectionUtils.isEmpty(groupCodeList)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<JobProjectGroup> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(JobProjectGroup::getCode, groupCodeList)
                .eq(JobProjectGroup::getOrgId, orgId);
        return jobProjectGroupMapper.selectList(queryWrapper);
    }

    @Override
    public List<JobProjectGroup> selectByExecutorUuid(String executorUUID) {
        LambdaQueryWrapper<JobProjectGroup> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(JobProjectGroup::getExecutorUuid, executorUUID);
        return jobProjectGroupMapper.selectList(queryWrapper);
    }

    @Override
    public void removeByExecutorUuid(String executorUUID) {
        LambdaQueryWrapper<JobProjectGroup> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(JobProjectGroup::getExecutorUuid, executorUUID);
        jobProjectGroupMapper.delete(queryWrapper);
    }

    @Override
    public void removeByIds(List<Long> removeGroupIds) {
        if (CollectionUtils.isEmpty(removeGroupIds)) {
            return;
        }
        jobProjectGroupMapper.deleteBatchIds(removeGroupIds);
    }

    @Override
    public PageResponse<JobProjectGroup> page(JobProjectGroupQuery query, Long pageNum, Long pageSize) {
        Page<JobProjectGroup> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<JobProjectGroup> queryWrapper = buildQueryWrapper(query);
        page = jobProjectGroupMapper.selectPage(page, queryWrapper);
        PageResponse<JobProjectGroup> result = new PageResponse<>();
        result.setDataList(page.getRecords());
        result.setTotal(page.getTotal());
        result.setPageNum(page.getPages());
        result.setPageSize(page.getSize());
        return result;
    }

    @Override
    public JobProjectGroup selectOne(JobProjectGroupQuery query) {
        LambdaQueryWrapper<JobProjectGroup> queryWrapper = buildQueryWrapper(query);
        queryWrapper.last("LIMIT 1");
        return jobProjectGroupMapper.selectOne(queryWrapper);
    }

    @Override
    public List<JobProjectGroup> selectList(JobProjectGroupQuery query) {
        LambdaQueryWrapper<JobProjectGroup> queryWrapper = buildQueryWrapper(query);
        return jobProjectGroupMapper.selectList(queryWrapper);
    }

    @Override
    public void insert(JobProjectGroup jobProjectGroup) {
        jobProjectGroupMapper.insert(jobProjectGroup);
    }

    private LambdaQueryWrapper<JobProjectGroup> buildQueryWrapper(JobProjectGroupQuery query) {
        LambdaQueryWrapper<JobProjectGroup> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Objects.nonNull(CurrentUser.getOrganizationId()),JobProjectGroup::getOrgId, CurrentUser.getOrganizationId());
        queryWrapper.eq(Objects.nonNull(query.getId()), JobProjectGroup::getId, query.getId());
        queryWrapper.in(!CollectionUtils.isEmpty(query.getIdList()), JobProjectGroup::getId, query.getIdList());
        queryWrapper.eq(StringUtils.isNotEmpty(query.getExecutorUuid()), JobProjectGroup::getExecutorUuid, query.getExecutorUuid());
        queryWrapper.like(StringUtils.isNotEmpty(query.getName()), JobProjectGroup::getName, query.getName());
        queryWrapper.eq(Objects.nonNull(query.getCode()), JobProjectGroup::getCode, query.getCode());
        queryWrapper.like(StringUtils.isNotEmpty(query.getDescription()), JobProjectGroup::getDescription, query.getDescription());
        queryWrapper.le(Objects.nonNull(query.getCreatedAtStart()), JobProjectGroup::getCreatedAt, query.getCreatedAtStart());
        queryWrapper.ge(Objects.nonNull(query.getCreatedAtEnd()), JobProjectGroup::getCreatedAt, query.getCreatedAtEnd());
        queryWrapper.le(Objects.nonNull(query.getUpdatedAtStart()), JobProjectGroup::getUpdatedAt, query.getUpdatedAtStart());
        queryWrapper.ge(Objects.nonNull(query.getUpdatedAtEnd()), JobProjectGroup::getUpdatedAt, query.getUpdatedAtEnd());
        return queryWrapper;
    }
}
