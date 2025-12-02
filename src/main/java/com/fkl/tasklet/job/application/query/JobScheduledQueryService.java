package com.fkl.tasklet.job.application.query;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.ScheduledListRequest;
import com.fkl.tasklet.job.domain.entity.JobScheduled;

public interface JobScheduledQueryService {
    ResponseResult list(ScheduledListRequest request);

    ResponseResult<JobScheduled> detail(Long id, Boolean lastHandler, Boolean project, Boolean projectGroup);

    ResponseResult nextTriggerTime(Long id);

    ResponseResult getNoticeConfig();
}
