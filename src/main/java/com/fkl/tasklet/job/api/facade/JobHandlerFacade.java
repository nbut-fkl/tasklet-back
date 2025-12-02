package com.fkl.tasklet.job.api.facade;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.response.JobStatisticsResponse;

/**
 * @author fkl
 * @since 2025/11/30 13:29
 */
public interface JobHandlerFacade {
    ResponseResult<JobStatisticsResponse> getJobStatistics();
}
