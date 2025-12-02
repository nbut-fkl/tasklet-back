package com.fkl.tasklet.notice.application.query;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.notice.api.dto.NoticeConfigDto;
import com.fkl.tasklet.notice.api.request.NoticeConfigListRequest;
import com.fkl.tasklet.notice.domain.entity.NoticeConfig;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/11 21:27
 */
public interface NoticeConfigQueryService {

    ResponseResult<List<NoticeConfig>> list(NoticeConfigListRequest request);

    ResponseResult enumData();

    ResponseResult<NoticeConfig> selectById(Long noticeConfigId);
}
