package com.fkl.tasklet.job.api.facade;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.domain.entity.JobScheduled;

/**
 * @author fkl
 * @since 2025/11/28 0:56
 */
public interface JobScheduledFacade {
    ResponseResult<JobScheduled> selectById(Long id, Boolean fillProject, Boolean fillProjectGroup);
}
