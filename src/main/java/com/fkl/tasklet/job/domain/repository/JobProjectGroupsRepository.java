package com.fkl.tasklet.job.domain.repository;

import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.job.domain.entity.JobProjectGroup;
import com.fkl.tasklet.job.domain.query.JobProjectGroupQuery;

import java.util.List;

public interface JobProjectGroupsRepository {

    List<JobProjectGroup> selectByOrgId(Long orgId);

    void insertBatch(List<JobProjectGroup> dataList);

    void saveIfNotExist(List<JobProjectGroup> dataList);

    List<JobProjectGroup> selectByCode(List<String> groupCodeList, Long orgId);

    List<JobProjectGroup> selectByExecutorUuid(String executorUUID);

    void removeByExecutorUuid(String executorUUID);

    void removeByIds(List<Long> removeGroupIds);

    PageResponse<JobProjectGroup> page(JobProjectGroupQuery query,Long pageNum,Long pageSize);

    JobProjectGroup selectOne(JobProjectGroupQuery query);

    List<JobProjectGroup> selectList(JobProjectGroupQuery query);

    void insert(JobProjectGroup jobProjectGroup);
}
