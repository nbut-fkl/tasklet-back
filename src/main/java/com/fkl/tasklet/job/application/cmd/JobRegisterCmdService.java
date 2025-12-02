package com.fkl.tasklet.job.application.cmd;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.JobRegisterHandleRequest;
import com.fkl.tasklet.job.api.request.JobUnRegisterHandleRequest;

public interface JobRegisterCmdService {
    ResponseResult handle(JobRegisterHandleRequest request);

    ResponseResult unregister(JobUnRegisterHandleRequest request);
}
