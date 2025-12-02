package com.fkl.tasklet.job.application.query;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.ProjectGroupsListRequest;

public interface JobProjectGroupsQryService {
    ResponseResult list(ProjectGroupsListRequest request);
}
