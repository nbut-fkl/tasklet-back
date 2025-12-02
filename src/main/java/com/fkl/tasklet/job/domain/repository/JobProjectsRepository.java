package com.fkl.tasklet.job.domain.repository;

import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.job.domain.entity.JobProject;
import com.fkl.tasklet.job.domain.query.JobProjectsQuery;

import java.util.List;

public interface JobProjectsRepository {
    void saveIfNotExist(List<JobProject> dataList);

    List<JobProject> selectByCode(List<String> codeList, List<Long> projectGroupIdList);

    List<JobProject> selectByExecutorUuid(String executorUUID);

    void removeByExecutorUuid(String executorUUID);

    Long countByExecutorUuidAndGroupId(String executorUuid, Long groupId);

    List<JobProject> selectByIds(List<Long> projectIds);

    void removeByIds(List<Long> removeProjectIds);

    PageResponse<JobProject> page(JobProjectsQuery query, Long pageNum, Long pageSize);

    JobProject selectOne(JobProjectsQuery query);

    List<JobProject> selectList(JobProjectsQuery query);

    void insert(JobProject jobProject);

    int update(JobProject jobProject);
}
