package com.fkl.tasklet.notice.application.cmd;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.notice.domain.entity.NoticeRecord;

/**
 * @author fkl
 * @since 2025/11/28 10:43
 */
public interface NoticeRecordCmdService {
    ResponseResult save(NoticeRecord data);;
}
