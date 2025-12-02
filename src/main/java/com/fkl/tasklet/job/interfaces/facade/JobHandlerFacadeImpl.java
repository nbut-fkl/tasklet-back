package com.fkl.tasklet.job.interfaces.facade;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.facade.JobHandlerFacade;
import com.fkl.tasklet.job.api.response.JobStatisticsResponse;
import com.fkl.tasklet.job.application.query.JobHandlerQueryService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * @author fkl
 * @since 2025/11/30 13:29
 */
@Component
public class JobHandlerFacadeImpl implements JobHandlerFacade {
    @Resource
    private JobHandlerQueryService jobHandlerQueryService;

    @Override
    public ResponseResult<JobStatisticsResponse> getJobStatistics() {
        return jobHandlerQueryService.getJobStatistics();
    }
}
