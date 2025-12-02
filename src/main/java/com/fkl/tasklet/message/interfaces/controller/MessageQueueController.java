package com.fkl.tasklet.message.interfaces.controller;

import com.fkl.tasklet.common.enums.MessageRabbitMqQueueTypeEnum;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.dto.MessageExchangeDto;
import com.fkl.tasklet.message.api.dto.MessageQueueDto;
import com.fkl.tasklet.message.api.request.ExchangeListRequest;
import com.fkl.tasklet.message.api.request.QueueListRequest;
import com.fkl.tasklet.message.api.request.QueueMessageListRequest;
import com.fkl.tasklet.message.api.request.QueueSendMessageRequest;
import com.fkl.tasklet.message.application.service.MessageExchangeService;
import com.fkl.tasklet.message.application.service.MessageQueueService;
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
@RequestMapping("/message/queue")
public class MessageQueueController {
    @Resource
    private MessageQueueService messageQueueService;

    @Value("${tasklet.mq.persistence:true}")
    private boolean persistence;

    @PostMapping("/list")
    @Operation(summary = "获取队列列表")
    public ResponseResult list(@RequestBody QueueListRequest request) {
        return messageQueueService.list(request, true);
    }

    @PostMapping("/add")
    @Operation(summary = "创建队列")
    public ResponseResult addOrUpdate(@RequestBody MessageQueueDto request) {
        if (Objects.isNull(request.getPersistence())) {
            request.setPersistence(persistence);
        }
        // TODO：目前队列类型默认
        request.setType(MessageRabbitMqQueueTypeEnum.DEFAULT.getCode());
        return messageQueueService.add(request);
    }

    @PostMapping("/delete")
    @Operation(summary = "删除队列")
    public ResponseResult delete(@RequestBody List<String> uniqueIdList) {
        return messageQueueService.delete(uniqueIdList);
    }

    @PostMapping("/detail/{uniqueId}")
    @Operation(summary = "获取队列详情")
    public ResponseResult detail(@RequestBody String uniqueId) {
        return messageQueueService.detail(uniqueId, true);
    }

    @PostMapping("/sendMessage")
    @Operation(summary = "发送消息")
    public ResponseResult sendMessage(@RequestBody QueueSendMessageRequest request) {
        return messageQueueService.sendMessage(request);
    }

    @PostMapping("/messageList")
    @Operation(summary = "获得队列的消息列表")
    public ResponseResult messageList(@RequestBody QueueMessageListRequest request) {
        return messageQueueService.messageList(request);
    }
}
