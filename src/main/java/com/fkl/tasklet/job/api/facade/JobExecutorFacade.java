package com.fkl.tasklet.job.api.facade;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.domain.entity.JobExecutor;

/**
 * @author fkl
 * @since 2025/11/28 0:51
 */
public interface JobExecutorFacade {
    ResponseResult<JobExecutor> selectById(Long jobId);
}
