package com.fkl.tasklet.notice.api.facade;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.notice.api.response.RecordStatisticsResponse;

/**
 * @author fkl
 * @since 2025/11/30 14:07
 */
public interface NoticeRecordFacade {
    ResponseResult<RecordStatisticsResponse> getRecordStatistics();
}
