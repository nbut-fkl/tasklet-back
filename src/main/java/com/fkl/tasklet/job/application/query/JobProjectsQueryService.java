package com.fkl.tasklet.job.application.query;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.ProjectsListRequest;

public interface JobProjectsQueryService {
    ResponseResult list(ProjectsListRequest request);
}
