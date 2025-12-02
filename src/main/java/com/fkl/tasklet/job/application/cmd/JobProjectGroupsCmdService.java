package com.fkl.tasklet.job.application.cmd;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.JobProjectGroupAddRequest;
import com.fkl.tasklet.job.domain.entity.JobProjectGroup;

public interface JobProjectGroupsCmdService {
    ResponseResult add(JobProjectGroupAddRequest request);
}
