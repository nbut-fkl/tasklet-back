package com.fkl.tasklet.job.interfaces.facade;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.facade.JobExecutorFacade;
import com.fkl.tasklet.job.application.query.JobExecutorQueryService;
import com.fkl.tasklet.job.domain.entity.JobExecutor;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * @author fkl
 * @since 2025/11/28 0:51
 */
@Component
public class JobExecutorFacadeImpl implements JobExecutorFacade {
    @Resource
    private JobExecutorQueryService jobExecutorQueryService;

    @Override
    public ResponseResult<JobExecutor> selectById(Long jobId) {
        return jobExecutorQueryService.selectById(jobId);
    }
}
