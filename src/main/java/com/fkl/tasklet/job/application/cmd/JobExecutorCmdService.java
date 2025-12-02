package com.fkl.tasklet.job.application.cmd;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.JobExecutorListRequest;
import com.fkl.tasklet.job.domain.entity.JobExecutor;

public interface JobExecutorCmdService {
    ResponseResult add(JobExecutor jobExecutor);
}
