package com.fkl.tasklet.notice.application.cmd;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.notice.api.dto.NoticeConfigDto;
import com.fkl.tasklet.notice.api.request.NoticeConfigListRequest;

/**
 * @author fkl
 * @since 2025/11/11 21:27
 */
public interface NoticeConfigCmdService {
    ResponseResult addOrUpdate(NoticeConfigDto request);
}
