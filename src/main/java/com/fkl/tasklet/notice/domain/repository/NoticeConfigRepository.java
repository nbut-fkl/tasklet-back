package com.fkl.tasklet.notice.domain.repository;

import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.notice.domain.entity.NoticeConfig;
import com.fkl.tasklet.notice.domain.query.NoticeConfigQuery;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/11 21:31
 */
public interface NoticeConfigRepository {
    List<NoticeConfig> selectList(NoticeConfigQuery query);

    NoticeConfig selectOne(NoticeConfigQuery query);

    PageResponse<NoticeConfig> selectPage(NoticeConfigQuery query, Long pageNumber, Long pageSize);

    int saveOrUpdate(NoticeConfig noticeConfig);

    NoticeConfig selectById(Long id);
}
