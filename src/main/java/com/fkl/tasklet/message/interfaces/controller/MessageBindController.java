package com.fkl.tasklet.message.interfaces.controller;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.dto.MessageBindDto;
import com.fkl.tasklet.message.api.request.BindDeleteRequest;
import com.fkl.tasklet.message.api.request.BindListRequest;
import com.fkl.tasklet.message.application.service.MessageBindService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

/**
 * @author fkl
 * @since 2025/11/13 11:34
 */
@RestController
@RequestMapping("/message/bind")
public class MessageBindController {
    @Resource
    private MessageBindService messageBindService;

    @Value("${tasklet.mq.persistence:true}")
    private boolean persistence;

    @PostMapping("/list")
    @Operation(summary = "获取绑定列表")
    public ResponseResult list(@RequestBody BindListRequest request) {
        return messageBindService.list(request,true);
    }

    @PostMapping("/add")
    @Operation(summary = "创建绑定")
    public ResponseResult addOrUpdate(@RequestBody MessageBindDto request) {
        if (Objects.isNull(request.getPersistence())) {
            request.setPersistence(persistence);
        }
        return messageBindService.add(request);
    }

    @PostMapping("/delete")
    @Operation(summary = "删除绑定")
    public ResponseResult delete(@RequestBody BindDeleteRequest request) {
        return messageBindService.delete(request);
    }
}
