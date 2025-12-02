package com.fkl.tasklet.notice.interfaces.controller;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.notice.api.request.NoticeDingConfigPageRequest;
import com.fkl.tasklet.notice.application.cmd.NoticeDingConfigCmdService;
import com.fkl.tasklet.notice.application.query.NoticeDingConfigQueryService;
import com.fkl.tasklet.notice.domain.entity.NoticeDingConfig;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * @author fkl
 * @since 2025/11/29 13:38
 */
@RestController
@RequestMapping("/notice/dingConfig")
public class NoticeDingConfigController {
    @Resource
    private NoticeDingConfigQueryService noticeDingConfigQueryService;

    @Resource
    private NoticeDingConfigCmdService noticeDingConfigCmdService;

    @PostMapping("/add")
    @Operation(summary = "添加")
    public ResponseResult add(@RequestBody NoticeDingConfig request) {
        return noticeDingConfigCmdService.add(request);
    }

    @PostMapping("/update")
    @Operation(summary = "添加")
    public ResponseResult update(@RequestBody NoticeDingConfig request) {
        return noticeDingConfigCmdService.update(request);
    }

    @PostMapping("/page")
    @Operation(summary = "分页")
    public ResponseResult list(@RequestBody NoticeDingConfigPageRequest request) {
        return noticeDingConfigQueryService.page(request);
    }

    @PostMapping("/list")
    @Operation(summary = "列表")
    public ResponseResult list() {
        return noticeDingConfigQueryService.list();
    }


    @PostMapping("/delete/{id}")
    @Operation(summary = "删除")
    public ResponseResult delete(@PathVariable("id") Long id) {
        return noticeDingConfigCmdService.delete(id);
    }
}
