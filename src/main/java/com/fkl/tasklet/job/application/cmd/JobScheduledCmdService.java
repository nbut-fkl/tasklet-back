package com.fkl.tasklet.job.application.cmd;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.JobScheduledAddOrUpdateRequest;
import com.fkl.tasklet.job.api.request.JobScheduledHandleOneRequest;

public interface JobScheduledCmdService {
    ResponseResult add(JobScheduledAddOrUpdateRequest request);

    ResponseResult handleOne(JobScheduledHandleOneRequest request);

    ResponseResult update(JobScheduledAddOrUpdateRequest request);

    ResponseResult delete(Long id);
}
