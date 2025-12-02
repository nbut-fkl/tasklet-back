package com.fkl.tasklet.job.interfaces.facade;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.facade.JobScheduledFacade;
import com.fkl.tasklet.job.application.query.JobScheduledQueryService;
import com.fkl.tasklet.job.domain.entity.JobScheduled;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * @author fkl
 * @since 2025/11/28 0:57
 */
@Component
public class JobScheduledFacadeImpl implements JobScheduledFacade {
    @Resource
    private JobScheduledQueryService jobScheduledQueryService;

    @Override
    public ResponseResult<JobScheduled> selectById(Long id, Boolean fillProject, Boolean fillProjectGroup) {
        return jobScheduledQueryService.detail(id, false, fillProject, fillProjectGroup);
    }
}
