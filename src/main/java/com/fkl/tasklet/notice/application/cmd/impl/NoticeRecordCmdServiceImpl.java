package com.fkl.tasklet.notice.application.cmd.impl;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.notice.application.cmd.NoticeRecordCmdService;
import com.fkl.tasklet.notice.domain.entity.NoticeRecord;
import com.fkl.tasklet.notice.domain.repository.NoticeRecordRepository;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * @author fkl
 * @since 2025/11/28 10:43
 */
@Service
public class NoticeRecordCmdServiceImpl implements NoticeRecordCmdService {
    @Resource
    private NoticeRecordRepository noticeRecordRepository;

    @Override
    public ResponseResult save(NoticeRecord data) {
        data.setCreatedAt(LocalDateTime.now());
        int ret = noticeRecordRepository.insertData(data);
        return ret > 0 ? ResponseResult.success() : ResponseResult.error("保存失败");
    }
}
