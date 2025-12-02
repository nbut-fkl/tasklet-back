package com.fkl.tasklet.message.application.service.impl.bind;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson2.JSON;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.dto.MessageBindDto;
import com.fkl.tasklet.message.api.dto.MessageExchangeDto;
import com.fkl.tasklet.message.api.dto.MessageQueueDto;
import com.fkl.tasklet.message.api.request.BindDeleteRequest;
import com.fkl.tasklet.message.api.request.BindListRequest;
import com.fkl.tasklet.message.application.config.client.RabbitmqMqClient;
import com.fkl.tasklet.message.application.service.MessageBindService;
import com.fkl.tasklet.message.application.utils.MessageBindFillUtil;
import com.fkl.tasklet.message.application.utils.RabbitMqHttpUtil;
import com.fkl.tasklet.message.domain.entity.MessageBind;
import com.fkl.tasklet.message.domain.httpRequest.CreateRabbitmqBindRequest;
import com.fkl.tasklet.message.domain.httpResponse.GetRabbitmqBindResponse;
import com.fkl.tasklet.message.domain.query.MessageBindQuery;
import com.fkl.tasklet.message.domain.repository.MessageBindRepository;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author fkl
 * @since 2025/11/16 14:22
 */
@Component
@Slf4j
@ConditionalOnProperty(name = "tasklet.mq.type", havingValue = "rabbitmq")
public class RabbitMqBindServiceImpl implements MessageBindService {
    @Resource
    private MessageBindRepository messageBindRepository;
    @Resource
    private RabbitMqHttpUtil rabbitMqHttpUtil;
    @Resource
    private RabbitmqMqClient rabbitmqMqClient;

    @Override
    public ResponseResult list(BindListRequest request, Boolean getDto) {
        ResponseResult<List<GetRabbitmqBindResponse>> result = null;
        if (StringUtils.isNotEmpty(request.getExchangeUniqueId())) {
            result = rabbitMqHttpUtil.getExchangeBindList(request.getExchangeUniqueId());
        } else if (StringUtils.isNotEmpty(request.getQueueUniqueId())) {
            result = rabbitMqHttpUtil.getQueueBindList(request.getQueueUniqueId());
        }
        if (Objects.isNull(result) || !result.isSuccess()) {
            return ResponseResult.error("获得绑定关系失败");
        }

        if (Objects.nonNull(getDto) && getDto) {
            List<MessageBindDto> dataList = result.getData().stream().map(x -> {
                MessageBind messageBind = x.getMessageBind();
                MessageBindFillUtil.doFill(messageBind);
                if (Objects.isNull(messageBind.getMessageExchange()) || Objects.isNull(messageBind.getMessageQueue())) {
                    return null;
                }
                MessageBindDto messageBindDto = BeanUtil.copyProperties(messageBind, MessageBindDto.class,
                        "messageExchange", "messageQueue");

                MessageExchangeDto exchangeDto = BeanUtil.copyProperties(messageBind.getMessageExchange(),
                        MessageExchangeDto.class, "arguments");
                exchangeDto.setArguments(JSON.parseObject(messageBind.getMessageExchange().getArguments(), Map.class));
                messageBindDto.setMessageExchange(exchangeDto);

                MessageQueueDto queueDto = BeanUtil.copyProperties(messageBind.getMessageQueue(),
                        MessageQueueDto.class, "arguments");
                queueDto.setArguments(JSON.parseObject(messageBind.getMessageQueue().getArguments(), Map.class));
                messageBindDto.setMessageQueue(queueDto);

                return messageBindDto;
            }).filter(Objects::nonNull).collect(Collectors.toList());
            return ResponseResult.success(dataList);
        } else {
            List<MessageBind> dataList = result.getData().stream().map(x -> {
                return x.getMessageBind();
            }).collect(Collectors.toList());
            return ResponseResult.success(dataList);
        }
    }

    @Override
    @Transactional
    public ResponseResult add(MessageBindDto request) {
        Long orgId = Objects.nonNull(request.getOrgId()) ? request.getOrgId() : CurrentUser.getOrganizationId();

        ResponseResult<List<MessageBind>> result = list(BindListRequest.builder()
                .exchangeUniqueId(request.getExchangeUniqueId())
                .build(), false);
        if (!result.isSuccess()) {
            return ResponseResult.error("获得绑定关系失败");
        }
        for (MessageBind bind : result.getData()) {
            if (bind.getQueueUniqueId().equals(request.getQueueUniqueId()) &&
                    bind.getRoutingKey().equals(request.getRoutingKey())) {
                return ResponseResult.error("该绑定关系已存在");
            }
        }

        LocalDateTime now = LocalDateTime.now();

        if (StringUtils.isEmpty(request.getExchangeUniqueId()) ||
                StringUtils.isEmpty(request.getQueueUniqueId())) {
            return ResponseResult.error("绑定的交换机和队列不能为空");
        }

        MessageBind messageBind = null;
        messageBind = BeanUtil.copyProperties(request, MessageBind.class);
        if (StringUtils.isEmpty(messageBind.getUniqueId())) {
            messageBind.setUniqueId(UUID.randomUUID().toString());
        }
        if (Objects.isNull(messageBind.getOrgId())) {
            messageBind.setOrgId(orgId);
        }
        if (Objects.isNull(messageBind.getUserId())) {
            messageBind.setUserId(CurrentUser.getUserId());
        }
        if (Objects.isNull(messageBind.getCreatedAt())) {
            messageBind.setCreatedAt(now);
        }
        if (Objects.isNull(messageBind.getUpdatedAt())) {
            messageBind.setUpdatedAt(now);
        }
        if (request.getPersistence()) {
            messageBind.setFixed(Objects.nonNull(request.getInit()) && request.getInit());
            messageBindRepository.save(messageBind);
        }

        // rabbitmq进行绑定
        Map<String, Object> arguments = new HashMap<>();
        arguments.put("messageBind", JSON.toJSONString(messageBind));
        rabbitMqHttpUtil.createBind(CreateRabbitmqBindRequest.builder()
                .arguments(arguments)
                .source(messageBind.getExchangeUniqueId())
                .destination(messageBind.getQueueUniqueId())
                .routing_key(messageBind.getRoutingKey())
                .build());

        rabbitmqMqClient.addBind(messageBind.getExchangeUniqueId(), messageBind.getQueueUniqueId(), messageBind.getRoutingKey());

        return ResponseResult.success(messageBind);
    }

    @Override
    @Transactional
    public ResponseResult delete(BindDeleteRequest request) {
        List<MessageBind> messageBindList = new ArrayList<>();
        List<String> keyList = request.getKeyList().stream().map(x -> {
            return x.getUniqueId() + "_" + x.getRoutingKey();
        }).collect(Collectors.toList());
        if ("exchange".equals(request.getType())) {
            ResponseResult<List<MessageBind>> result = list(BindListRequest.builder()
                    .exchangeUniqueId(request.getRootUniqueId())
                    .build(), false);
            if (!result.isSuccess()) {
                return ResponseResult.error("查询交换机绑定数据失败");
            }
            messageBindList = result.getData().stream().filter(x -> {
                return keyList.contains(x.getUniqueId() + "_" + x.getRoutingKey());
            }).collect(Collectors.toList());
        } else if ("queue".equals(request.getType())) {
            ResponseResult<List<MessageBind>> result = list(BindListRequest.builder()
                    .queueUniqueId(request.getRootUniqueId())
                    .build(), false);
            if (!result.isSuccess()) {
                return ResponseResult.error("查询交换机绑定数据失败");
            }
            messageBindList = result.getData().stream().filter(x -> {
                return keyList.contains(x.getUniqueId() + "_" + x.getRoutingKey());
            }).collect(Collectors.toList());
        }
        for (MessageBind messageBind : messageBindList) {
            if(Objects.nonNull(messageBind.getFixed()) && messageBind.getFixed()){
                return ResponseResult.error("固定绑定无法解绑");
            }
        }
        List<String> uniqueIdList = messageBindList.stream().map(MessageBind::getUniqueId).collect(Collectors.toList());
        // 删除数据库绑定数据
        messageBindRepository.removeByUniqueIdList(uniqueIdList);
        // 删除rabbitmq数据
        for (MessageBind messageBind : messageBindList) {
            ResponseResult<List<GetRabbitmqBindResponse>> result = rabbitMqHttpUtil.getQueueBindList(messageBind.getQueueUniqueId());
            if (!result.isSuccess()) {
                log.error("查询队列绑定数据失败");

            }
            List<GetRabbitmqBindResponse> bindList = result.getData();
            for (GetRabbitmqBindResponse bind : bindList) {
                if (Objects.equals(messageBind.getExchangeUniqueId(), bind.getSource()) &&
                        Objects.equals(messageBind.getQueueUniqueId(), bind.getDestination()) &&
                        Objects.equals(messageBind.getRoutingKey(), bind.getRoutingKey())) {
                    rabbitMqHttpUtil.removeBind(messageBind.getExchangeUniqueId(), messageBind.getQueueUniqueId(), bind.getPropertiesKey());
                    break;
                }
            }
            rabbitmqMqClient.deleteBind(messageBind.getExchangeUniqueId(), messageBind.getQueueUniqueId(),
                    messageBind.getRoutingKey());
        }
        return ResponseResult.success();
    }

    @Override
    public ResponseResult<List<MessageBind>> selectFixedList() {
        return ResponseResult.success(messageBindRepository.selectList(MessageBindQuery.builder()
                .fixed(true)
                .build()));
    }
}
