package com.fkl.tasklet.notice.interfaces.facade;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.notice.api.facade.NoticeRecordFacade;
import com.fkl.tasklet.notice.api.response.RecordStatisticsResponse;
import com.fkl.tasklet.notice.application.query.NoticeRecordQueryService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * @author fkl
 * @since 2025/11/30 14:07
 */
@Component
public class NoticeRecordFacadeImpl implements NoticeRecordFacade {
    @Resource
    private NoticeRecordQueryService noticeRecordQueryService;
    @Override
    public ResponseResult<RecordStatisticsResponse> getRecordStatistics() {
        return noticeRecordQueryService.getRecordStatistics();
    }
}
