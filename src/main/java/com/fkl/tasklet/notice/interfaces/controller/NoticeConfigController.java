package com.fkl.tasklet.notice.interfaces.controller;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.notice.api.dto.NoticeConfigDto;
import com.fkl.tasklet.notice.api.request.NoticeConfigListRequest;
import com.fkl.tasklet.notice.application.cmd.NoticeConfigCmdService;
import com.fkl.tasklet.notice.application.query.NoticeConfigQueryService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author fkl
 * @since 2025/11/11 21:16
 */
@RestController
@RequestMapping("/notice/config")
public class NoticeConfigController {
    @Resource
    private NoticeConfigCmdService noticeConfigCmdService;

    @Resource
    private NoticeConfigQueryService noticeConfigQueryService;

    @PostMapping("/list")
    @Operation(summary = "列表")
    public ResponseResult list(@RequestBody NoticeConfigListRequest request) {
        return noticeConfigQueryService.list(request);
    }

    @PostMapping("/addOrUpdate")
    @Operation(summary = "添加/修改")
    public ResponseResult addOrUpdate(@RequestBody NoticeConfigDto request) {
        return noticeConfigCmdService.addOrUpdate(request);
    }

    @PostMapping("/enumData")
    @Operation(summary = "获得枚举数据")
    public ResponseResult enumData() {
        return noticeConfigQueryService.enumData();
    }
}
