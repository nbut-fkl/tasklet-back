package com.fkl.tasklet.job.application.cmd;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.JobProjectAddRequest;
import com.fkl.tasklet.job.api.request.ProjectsListRequest;
import com.fkl.tasklet.job.domain.entity.JobProject;

public interface JobProjectsCmdService {

    ResponseResult add(JobProjectAddRequest request);
}
