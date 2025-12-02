package com.fkl.tasklet.notice.interfaces.controller;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.notice.api.request.NoticeRecordPageRequest;
import com.fkl.tasklet.notice.application.query.NoticeRecordQueryService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * @author fkl
 * @since 2025/11/29 16:44
 */
@RestController
@RequestMapping("/notice/record")
public class NoticeRecordController {
    @Resource
    private NoticeRecordQueryService noticeRecordQueryService;

    @PostMapping("/page")
    @Operation(summary = "分页查询")
    public ResponseResult page(@RequestBody NoticeRecordPageRequest request) {
        return noticeRecordQueryService.page(request);
    }

    @GetMapping("/enum")
    @Operation(summary = "获得枚举列表")
    public ResponseResult getEnum() {
        return noticeRecordQueryService.getEnum();
    }
}
