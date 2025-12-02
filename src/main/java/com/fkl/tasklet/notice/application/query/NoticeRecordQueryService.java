package com.fkl.tasklet.notice.application.query;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.notice.api.request.NoticeRecordPageRequest;
import com.fkl.tasklet.notice.api.response.RecordStatisticsResponse;

/**
 * @author fkl
 * @since 2025/11/29 16:48
 */
public interface NoticeRecordQueryService {
    ResponseResult page(NoticeRecordPageRequest request);

    ResponseResult getEnum();

    ResponseResult<RecordStatisticsResponse> getRecordStatistics();
}
