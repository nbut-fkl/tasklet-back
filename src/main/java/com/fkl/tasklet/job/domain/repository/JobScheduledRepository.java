package com.fkl.tasklet.job.domain.repository;

import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.job.domain.entity.JobScheduled;
import com.fkl.tasklet.job.domain.query.JobScheduledQuery;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

public interface JobScheduledRepository {
    void saveIfNotExist(List<JobScheduled> dataList);

    List<JobScheduled> selectByExecutorUuid(String executorUUID);

    void saveOrUpdate(List<JobScheduled> jobScheduleds);

    void removeByExecutorUuid(String executorUUID);

    int removeByIds(List<Long> jobIds);

    List<JobScheduled> selectAutoRegisteredJobsWithLastHeartbeatBefore(LocalDateTime timeoutThreshold);

    Long countByExecutorUuidAndProjectId(String executorUuid, Long projectId);

    List<JobScheduled> selectByRange(long startTime, long endTime);

    PageResponse<JobScheduled> page(JobScheduledQuery query, Long pageNum, Long pageSize);

    JobScheduled selectById(Long id);

    List<JobScheduled> selectByTriggerTimeLeNow(Date now);


    void update(JobScheduled jobScheduled);

    JobScheduled selectOne(JobScheduledQuery query);

    void insert(JobScheduled jobScheduled);

    List<JobScheduled> selectList(JobScheduledQuery scheduleQuery);
}
