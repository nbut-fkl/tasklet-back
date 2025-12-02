package com.fkl.tasklet.job.interfaces.controller;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.JobExecutorListRequest;
import com.fkl.tasklet.job.application.cmd.JobExecutorCmdService;
import com.fkl.tasklet.job.application.query.JobExecutorQueryService;
import com.fkl.tasklet.job.domain.entity.JobExecutor;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/job/executor")
public class JobExecutorController {
    @Resource
    private JobExecutorQueryService jobExecutorQueryService;

    @Resource
    private JobExecutorCmdService jobExecutorCmdService;

    @PostMapping("/list")
    @Operation(summary = "执行器列表")
    public ResponseResult list(@RequestBody JobExecutorListRequest request) {
        return jobExecutorQueryService.list(request);
    }

    @PostMapping("/add")
    @Operation(summary = "添加执行器")
    public ResponseResult add(@RequestBody JobExecutor jobExecutor) {
        return jobExecutorCmdService.add(jobExecutor);
    }
}
