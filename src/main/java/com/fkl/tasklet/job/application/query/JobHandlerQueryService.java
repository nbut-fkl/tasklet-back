package com.fkl.tasklet.job.application.query;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.JobCallbackRequest;
import com.fkl.tasklet.job.api.request.JobHandlerListRequest;
import com.fkl.tasklet.job.api.request.JobStepCallbackRequest;
import com.fkl.tasklet.job.api.response.JobStatisticsResponse;

public interface JobHandlerQueryService {

    ResponseResult list(JobHandlerListRequest request);

    ResponseResult<JobStatisticsResponse> getJobStatistics();
}
