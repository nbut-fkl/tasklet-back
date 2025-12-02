package com.fkl.tasklet.job.interfaces.controller;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.JobRegisterHandleRequest;
import com.fkl.tasklet.job.api.request.JobUnRegisterHandleRequest;
import com.fkl.tasklet.job.application.cmd.JobRegisterCmdService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/job/register")
public class JobRegisterController {
    @Resource
    private JobRegisterCmdService jobRegisterCmdService;

    @PostMapping("/handle")
    @Operation(summary = "任务注册操作")
    public ResponseResult handle(@RequestBody JobRegisterHandleRequest request) {
        return jobRegisterCmdService.handle(request);
    }

    @PostMapping("/unregister")
    @Operation(summary = "任务取消注册操作")
    public ResponseResult unregister(@RequestBody JobUnRegisterHandleRequest request) {
        return jobRegisterCmdService.unregister(request);
    }
}
