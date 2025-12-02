package com.fkl.tasklet.job.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.job.domain.entity.JobProject;
import com.fkl.tasklet.job.domain.query.JobProjectsQuery;
import com.fkl.tasklet.job.domain.repository.JobProjectsRepository;
import com.fkl.tasklet.job.infrastructure.mapper.JobProjectMapper;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class JobProjectsRepositoryImpl implements JobProjectsRepository {
    @Resource
    private JobProjectMapper jobProjectMapper;

    @Override
    public void saveIfNotExist(List<JobProject> dataList) {
        jobProjectMapper.saveIfNotExist(dataList);
    }

    @Override
    public List<JobProject> selectByCode(List<String> codeList, List<Long> projectgroupIdList) {
        if (CollectionUtils.isEmpty(codeList) || CollectionUtils.isEmpty(projectgroupIdList)) {
            return new ArrayList<>();
        }
        JobProjectsQuery query = new JobProjectsQuery();
        query.setCodeList(codeList);
        query.setProjectGroupIdList(projectgroupIdList);
        return selectList(query);
    }

    @Override
    public List<JobProject> selectByExecutorUuid(String executorUUID) {
        JobProjectsQuery query = new JobProjectsQuery();
        query.setExecutorUuid(executorUUID);
        return selectList(query);
    }

    @Override
    public void removeByExecutorUuid(String executorUUID) {
        JobProjectsQuery query = new JobProjectsQuery();
        query.setExecutorUuid(executorUUID);
        jobProjectMapper.delete(buildLambdaQueryWrapper(query));
    }

    @Override
    public Long countByExecutorUuidAndGroupId(String executorUuid, Long groupId) {
        JobProjectsQuery query = new JobProjectsQuery();
        query.setExecutorUuid(executorUuid);
        query.setProjectGroupId(groupId);
        return jobProjectMapper.selectCount(buildLambdaQueryWrapper(query));
    }

    @Override
    public List<JobProject> selectByIds(List<Long> projectIds) {
        if (CollectionUtils.isEmpty(projectIds)) {
            return new ArrayList<>();
        }
        JobProjectsQuery query = new JobProjectsQuery();
        query.setIdList(projectIds);
        return selectList(query);
    }

    @Override
    public void removeByIds(List<Long> removeProjectIds) {
        if (CollectionUtils.isEmpty(removeProjectIds)) {
            return;
        }
        JobProjectsQuery query = new JobProjectsQuery();
        query.setIdList(removeProjectIds);
        LambdaQueryWrapper<JobProject> queryWrapper = buildLambdaQueryWrapper(query);
        jobProjectMapper.delete(queryWrapper);
    }

    @Override
    public PageResponse<JobProject> page(JobProjectsQuery query, Long pageNum, Long pageSize) {
        Page<JobProject> page = new Page<>();
        page.setCurrent(pageNum);
        page.setSize(pageSize);

        LambdaQueryWrapper<JobProject> queryWrapper = buildLambdaQueryWrapper(query);

        page = jobProjectMapper.selectPage(page, queryWrapper);
        PageResponse<JobProject> result = new PageResponse<>();
        result.setDataList(page.getRecords());
        result.setTotal(page.getTotal());
        result.setPageNum(page.getPages());
        result.setPageSize(page.getSize());
        return result;
    }

    @Override
    public JobProject selectOne(JobProjectsQuery query) {
        LambdaQueryWrapper<JobProject> queryWrapper = buildLambdaQueryWrapper(query);
        queryWrapper.last("LIMIT 1");
        return jobProjectMapper.selectOne(queryWrapper);
    }

    @Override
    public List<JobProject> selectList(JobProjectsQuery query) {
        LambdaQueryWrapper<JobProject> queryWrapper = buildLambdaQueryWrapper(query);
        return jobProjectMapper.selectList(queryWrapper);
    }

    @Override
    public void insert(JobProject jobProject) {
        if (Objects.isNull(jobProject.getOrgId())) {
            jobProject.setOrgId(CurrentUser.getOrganizationId());
        }
        jobProjectMapper.insert(jobProject);
    }

    @Override
    public int update(JobProject jobProject) {
        return jobProjectMapper.update(jobProject, null);
    }

    private LambdaQueryWrapper<JobProject> buildLambdaQueryWrapper(JobProjectsQuery query) {
        LambdaQueryWrapper<JobProject> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Objects.nonNull(CurrentUser.getOrganizationId()), JobProject::getOrgId, CurrentUser.getOrganizationId());
        queryWrapper.eq(Objects.nonNull(query.getId()), JobProject::getId, query.getId());
        queryWrapper.in(!CollectionUtils.isEmpty(query.getIdList()), JobProject::getId, query.getIdList());
        queryWrapper.eq(Objects.nonNull(query.getExecutorUuid()), JobProject::getExecutorUuid, query.getExecutorUuid());
        queryWrapper.eq(Objects.nonNull(query.getProjectGroupId()), JobProject::getProjectGroupId, query.getProjectGroupId());
        queryWrapper.in(!CollectionUtils.isEmpty(query.getProjectGroupIdList()), JobProject::getProjectGroupId, query.getProjectGroupIdList());
        queryWrapper.eq(StringUtils.isNotEmpty(query.getName()), JobProject::getName, query.getName());
        queryWrapper.eq(StringUtils.isNotEmpty(query.getCode()), JobProject::getCode, query.getCode());
        queryWrapper.in(!CollectionUtils.isEmpty(query.getCodeList()), JobProject::getCode, query.getCodeList());
        queryWrapper.eq(StringUtils.isNotEmpty(query.getDescription()), JobProject::getDescription, query.getDescription());
        queryWrapper.eq(Objects.nonNull(query.getCreatorUserId()), JobProject::getCreatorUserId, query.getCreatorUserId());
        queryWrapper.le(Objects.nonNull(query.getCreatedAtStart()), JobProject::getCreatedAt, query.getCreatedAtStart());
        queryWrapper.ge(Objects.nonNull(query.getCreatedAtEnd()), JobProject::getCreatedAt, query.getCreatedAtEnd());
        queryWrapper.le(Objects.nonNull(query.getUpdatedAtStart()), JobProject::getUpdatedAt, query.getUpdatedAtStart());
        queryWrapper.ge(Objects.nonNull(query.getUpdatedAtEnd()), JobProject::getUpdatedAt, query.getUpdatedAtEnd());
        return queryWrapper;
    }
}
