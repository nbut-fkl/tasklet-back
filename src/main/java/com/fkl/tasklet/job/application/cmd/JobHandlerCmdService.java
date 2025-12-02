package com.fkl.tasklet.job.application.cmd;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.JobCallbackRequest;
import com.fkl.tasklet.job.api.request.JobStepCallbackRequest;
import com.fkl.tasklet.job.api.request.JobNoticeRequest;

public interface JobHandlerCmdService {
    ResponseResult callback(JobCallbackRequest request);

    ResponseResult stepCallback(JobStepCallbackRequest request);

    ResponseResult notice(JobNoticeRequest request);
}
