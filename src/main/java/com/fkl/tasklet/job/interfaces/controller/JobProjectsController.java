package com.fkl.tasklet.job.interfaces.controller;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.JobProjectAddRequest;
import com.fkl.tasklet.job.api.request.ProjectsListRequest;
import com.fkl.tasklet.job.application.cmd.JobProjectsCmdService;
import com.fkl.tasklet.job.application.query.JobProjectsQueryService;
import com.fkl.tasklet.job.domain.entity.JobProject;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/job/projects")
public class JobProjectsController {
    @Resource
    private JobProjectsQueryService jobProjectsQueryService;

    @Resource
    private JobProjectsCmdService jobProjectsCmdService;

    @PostMapping("/list")
    @Operation(summary = "项目表查询")
    public ResponseResult list(@RequestBody ProjectsListRequest request) {
        return jobProjectsQueryService.list(request);
    }

    @PostMapping("/add")
    @Operation(summary = "添加项目")
    public ResponseResult add(@RequestBody JobProjectAddRequest request) {
        return jobProjectsCmdService.add(request);
    }
}
