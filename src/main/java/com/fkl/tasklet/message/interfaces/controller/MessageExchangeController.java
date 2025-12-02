package com.fkl.tasklet.message.interfaces.controller;

import com.fkl.tasklet.common.enums.MessageRabbitMqExchangeTypeEnum;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.dto.MessageExchangeDto;
import com.fkl.tasklet.message.api.request.ExchangeListRequest;
import com.fkl.tasklet.message.api.request.ExchangeSendMessageRequest;
import com.fkl.tasklet.message.application.service.MessageExchangeService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * @author fkl
 * @since 2025/11/13 11:34
 */
@RestController
@RequestMapping("/message/exchange")
public class MessageExchangeController {
    @Resource
    private MessageExchangeService messageExchangeService;

    @Value("${tasklet.mq.persistence:true}")
    private boolean persistence;

    @PostMapping("/list")
    @Operation(summary = "获取交换机列表")
    public ResponseResult list(@RequestBody ExchangeListRequest request) {
        return messageExchangeService.list(request, true);
    }

    @PostMapping("/add")
    @Operation(summary = "创建交换机")
    public ResponseResult addOrUpdate(@RequestBody MessageExchangeDto request) {
        if (Objects.isNull(request.getPersistence())) {
            request.setPersistence(persistence);
        }
        // TODO:目前交换机类型默认
        request.setType(MessageRabbitMqExchangeTypeEnum.DIRECT.getCode());
        return messageExchangeService.add(request);
    }

    @PostMapping("/delete")
    @Operation(summary = "删除交换机")
    public ResponseResult delete(@RequestBody List<String> uniqueIdList) {
        return messageExchangeService.delete(uniqueIdList);
    }

    @PostMapping("/detail/{uniqueId}")
    @Operation(summary = "获得交换机详情")
    public ResponseResult detail(@PathVariable String uniqueId) {
        return messageExchangeService.detail(uniqueId, true);
    }

    @PostMapping("/sendMessage")
    public ResponseResult sendMessage(@RequestBody ExchangeSendMessageRequest request) {
        return messageExchangeService.sendMessage(request);
    }
}
