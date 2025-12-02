package com.fkl.tasklet.job.interfaces.controller;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.JobProjectGroupAddRequest;
import com.fkl.tasklet.job.api.request.ProjectGroupsListRequest;
import com.fkl.tasklet.job.application.cmd.JobProjectGroupsCmdService;
import com.fkl.tasklet.job.application.query.JobProjectGroupsQryService;
import com.fkl.tasklet.job.domain.entity.JobProjectGroup;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/job/projectGroups")
public class JobProjectGroupsController {
    @Resource
    private JobProjectGroupsQryService jobProjectGroupsQryService;

    @Resource
    private JobProjectGroupsCmdService jobProjectGroupsCmdService;

    @PostMapping("/list")
    @Operation(summary = "获得用户组列表")
    public ResponseResult list(@RequestBody ProjectGroupsListRequest request) {
        return jobProjectGroupsQryService.list(request);
    }

    @PostMapping("/add")
    @Operation(summary = "添加项目组")
    public ResponseResult add(@RequestBody JobProjectGroupAddRequest request) {
        return jobProjectGroupsCmdService.add(request);
    }
}
