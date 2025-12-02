package com.fkl.tasklet.job.interfaces.controller;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.JobCallbackRequest;
import com.fkl.tasklet.job.api.request.JobHandlerListRequest;
import com.fkl.tasklet.job.api.request.JobStepCallbackRequest;
import com.fkl.tasklet.job.api.request.JobNoticeRequest;
import com.fkl.tasklet.job.application.cmd.JobHandlerCmdService;
import com.fkl.tasklet.job.application.query.JobHandlerQueryService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/job/handler")
public class JobHandlerController {
    @Resource
    private JobHandlerCmdService jobHandlerCmdService;

    @Resource
    private JobHandlerQueryService jobHandlerQueryService;

    @PostMapping("/callback")
    @Operation(summary = "获得执行回调结果")
    public ResponseResult jobCallback(@RequestBody JobCallbackRequest request) {
        return jobHandlerCmdService.callback(request);
    }

    @PostMapping("/list")
    @Operation(summary = "执行数据列表")
    public ResponseResult list(@RequestBody JobHandlerListRequest request) {
        return jobHandlerQueryService.list(request);
    }

    @PostMapping("/step/callback")
    @Operation(summary = "每步的回调")
    public ResponseResult stepCallback(@RequestBody JobStepCallbackRequest request) {
        return jobHandlerCmdService.stepCallback(request);
    }

    @PostMapping("/notice")
    @Operation(summary = "任务执行通知")
    public ResponseResult notice(@RequestBody JobNoticeRequest request) {
        return jobHandlerCmdService.notice(request);
    }
}
