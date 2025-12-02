package com.fkl.tasklet.notice.domain.repository;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.notice.api.response.RecordStatisticsResponse;
import com.fkl.tasklet.notice.domain.entity.NoticeRecord;
import com.fkl.tasklet.notice.domain.query.NoticeRecordQuery;

import java.time.LocalDateTime;

/**
 * @author fkl
 * @since 2025/11/28 10:45
 */
public interface NoticeRecordRepository {
    int insertData(NoticeRecord data);
    ResponseResult selectPage(NoticeRecordQuery build, Long pageNum, Long pageSize);

    RecordStatisticsResponse countStatistics(LocalDateTime startOfDay, LocalDateTime endOfDay);
}
