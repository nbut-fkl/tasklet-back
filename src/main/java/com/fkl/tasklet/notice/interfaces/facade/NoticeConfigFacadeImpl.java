package com.fkl.tasklet.notice.interfaces.facade;

import com.fkl.tasklet.common.enums.NoticeConfigApplicationEnum;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.notice.api.facade.NoticeConfigFacade;
import com.fkl.tasklet.notice.api.request.NoticeConfigListRequest;
import com.fkl.tasklet.notice.application.query.NoticeConfigQueryService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * @author fkl
 * @since 2025/11/12 0:36
 */
@Component
public class NoticeConfigFacadeImpl implements NoticeConfigFacade {
    @Resource
    private NoticeConfigQueryService noticeConfigQueryService;

    @Override
    public ResponseResult selectJobNoticeConfig() {
        NoticeConfigListRequest request = NoticeConfigListRequest.builder()
                .application(Arrays.asList(NoticeConfigApplicationEnum.JOB.getCode()))
                .pageNumber(1L)
                .pageSize(Long.valueOf(Integer.MAX_VALUE))
                .build();
        ResponseResult pageResponse = noticeConfigQueryService.list(request);
        return ResponseResult.success(pageResponse.getData());
    }
}
