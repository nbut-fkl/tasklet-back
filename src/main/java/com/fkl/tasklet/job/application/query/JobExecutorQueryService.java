package com.fkl.tasklet.job.application.query;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.JobExecutorListRequest;
import com.fkl.tasklet.job.domain.entity.JobExecutor;

public interface JobExecutorQueryService {
    ResponseResult list(JobExecutorListRequest request);

    ResponseResult<JobExecutor> selectById(Long id);

}
