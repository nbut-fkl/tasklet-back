package com.fkl.tasklet.job.interfaces.controller;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.JobScheduledAddOrUpdateRequest;
import com.fkl.tasklet.job.api.request.JobScheduledHandleOneRequest;
import com.fkl.tasklet.job.api.request.ScheduledListRequest;
import com.fkl.tasklet.job.application.cmd.JobScheduledCmdService;
import com.fkl.tasklet.job.application.query.JobScheduledQueryService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/job/scheduled")
public class JobScheduledController {
    @Resource
    private JobScheduledQueryService jobScheduledQueryService;

    @Resource
    private JobScheduledCmdService jobScheduledCmdService;

    @PostMapping("/list")
    @Operation(summary = "任务列表")
    public ResponseResult list(@RequestBody ScheduledListRequest request) {
        return jobScheduledQueryService.list(request);
    }

    @PostMapping("/detail/{id}")
    @Operation(summary = "任务详情")
    public ResponseResult detail(@PathVariable("id") Long id) {
        return jobScheduledQueryService.detail(id, true, false, false);
    }

    @PostMapping("/add")
    @Operation(summary = "添加项目分组")
    public ResponseResult add(@RequestBody JobScheduledAddOrUpdateRequest request) {
        return jobScheduledCmdService.add(request);
    }

    @PostMapping("/handleOne")
    @Operation(summary = "执行一次任务")
    public ResponseResult handleOne(@RequestBody JobScheduledHandleOneRequest request) {
        return jobScheduledCmdService.handleOne(request);
    }

    @PostMapping("/nextTriggerTime/{id}")
    @Operation(summary = "获得下一次执行时间")
    public ResponseResult nextTriggerTime(@PathVariable("id") Long id) {
        return jobScheduledQueryService.nextTriggerTime(id);
    }

    @PostMapping("/update")
    @Operation(summary = "修改任务")
    public ResponseResult update(@RequestBody JobScheduledAddOrUpdateRequest request) {
        return jobScheduledCmdService.update(request);
    }

    @PostMapping("/delete/{id}")
    @Operation(summary = "删除任务")
    public ResponseResult delete(@PathVariable("id") Long id) {
        return jobScheduledCmdService.delete(id);
    }

    @PostMapping("/noticeConfig")
    @Operation(summary = "获得通知配置数据")
    public ResponseResult getNoticeConfig() {
        return jobScheduledQueryService.getNoticeConfig();
    }

}
