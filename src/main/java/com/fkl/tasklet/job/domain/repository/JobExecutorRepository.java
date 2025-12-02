package com.fkl.tasklet.job.domain.repository;

import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.job.domain.entity.JobExecutor;
import com.fkl.tasklet.job.domain.query.JobExecutorQuery;

import java.time.LocalDateTime;
import java.util.List;

public interface JobExecutorRepository {
    JobExecutor selectByUniqueId(String uniqueId);

    void saveOrUpdate(JobExecutor jobExecutor);

    List<JobExecutor> selectByIds(List<Long> idList);

    void removeByUniqueId(String uniqueId);

    List<JobExecutor> selectAutoRegisteredJobsWithLastHeartbeatBefore(LocalDateTime timeoutThreshold);

    void removeByIds(List<Long> idList);

    PageResponse<JobExecutor> page(JobExecutorQuery query, Long pageSize, Long pageNum);

    JobExecutor selectById(Long executorId);

    List<JobExecutor> selectByUniqueIdList(List<String> executorUuidList);

    JobExecutor selectOne(JobExecutorQuery query);

    List<JobExecutor> selectList(JobExecutorQuery query);
}
