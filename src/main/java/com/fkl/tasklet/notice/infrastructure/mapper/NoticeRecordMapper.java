package com.fkl.tasklet.notice.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fkl.tasklet.notice.api.response.RecordStatisticsResponse;
import com.fkl.tasklet.notice.domain.entity.NoticeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

/**
 * @author fkl
 * @since 2025/11/28 10:46
 */
@Mapper
public interface NoticeRecordMapper extends BaseMapper<NoticeRecord> {
    RecordStatisticsResponse countStatistics(@Param("startTime") LocalDateTime startOfDay,
                                             @Param("endTime") LocalDateTime endOfDay,
                                             @Param("orgId") Long orgId);
}
