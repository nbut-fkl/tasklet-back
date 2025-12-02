package com.fkl.tasklet.message.application.service.impl.queue;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson2.JSON;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.exception.BizException;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.dto.MessageQueueDto;
import com.fkl.tasklet.message.api.request.QueueListRequest;
import com.fkl.tasklet.message.api.request.QueueMessageListRequest;
import com.fkl.tasklet.message.api.request.QueueSendMessageRequest;
import com.fkl.tasklet.message.api.response.QueueMessageListResponse;
import com.fkl.tasklet.message.application.config.client.RabbitmqMqClient;
import com.fkl.tasklet.message.application.service.MessageQueueService;
import com.fkl.tasklet.message.application.utils.RabbitMqHttpUtil;
import com.fkl.tasklet.message.domain.entity.MessageQueue;
import com.fkl.tasklet.message.domain.httpRequest.CreateRabbitmqQueueRequest;
import com.fkl.tasklet.message.domain.httpResponse.GetRabbitMqQueueResponse;
import com.fkl.tasklet.message.domain.query.MessageQueueQuery;
import com.fkl.tasklet.message.domain.repository.MessageBindRepository;
import com.fkl.tasklet.message.domain.repository.MessageQueueRepository;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author fkl
 * @since 2025/11/14 21:05
 */
@Service
@ConditionalOnProperty(name = "tasklet.mq.type", havingValue = "rabbitmq")
@Slf4j
public class RabbitMqQueueServiceImpl implements MessageQueueService {
    @Resource
    private RabbitMqHttpUtil rabbitMqHttpUtil;

    @Resource
    private MessageQueueRepository messageQueueRepository;

    @Resource
    private MessageBindRepository messageBindRepository;

    @Resource
    private RabbitmqMqClient rabbitmqMqClient;

    @Override
    public ResponseResult list(QueueListRequest request, Boolean getDto) {
        ResponseResult<List<GetRabbitMqQueueResponse>> result = rabbitMqHttpUtil.getQueueList();
        if (!result.isSuccess()) {
            return ResponseResult.error("查询队列列表数据失败");
        }
        if (Objects.isNull(request.getOrgId())) {
            request.setOrgId(CurrentUser.getOrganizationId());
        }

        if (Objects.isNull(getDto) || getDto) {
            List<MessageQueueDto> dataList = result.getData().stream().map(x -> {
                MessageQueue messageQueue = x.getMessageQueue();
                MessageQueueDto dto = BeanUtil.copyProperties(messageQueue, MessageQueueDto.class, "arguments");
                dto.setArguments(JSON.parseObject(messageQueue.getArguments(), Map.class));
                return dto;
            }).filter(x -> {
                if (!x.getOrgId().equals(request.getOrgId())) {
                    return false;
                }
                if (StringUtils.isNotEmpty(request.getName())) {
                    if (!x.getName().contains(request.getName())) {
                        return false;
                    }
                }
                if (CollectionUtils.isNotEmpty(request.getUniqueIdList())) {
                    if (!request.getUniqueIdList().contains(x.getUniqueId())) {
                        return false;
                    }
                }
                return true;
            }).collect(Collectors.toList());
            return ResponseResult.success(dataList);
        } else {
            List<MessageQueue> dataList = result.getData().stream().map(x -> {
                MessageQueue messageQueue = x.getMessageQueue();
                return messageQueue;
            }).filter(x -> {
                if (!x.getOrgId().equals(request.getOrgId())) {
                    return false;
                }
                if (StringUtils.isNotEmpty(request.getName())) {
                    if (!x.getName().contains(request.getName())) {
                        return false;
                    }
                }
                if (CollectionUtils.isNotEmpty(request.getUniqueIdList())) {
                    if (!request.getUniqueIdList().contains(x.getUniqueId())) {
                        return false;
                    }
                }
                return true;
            }).collect(Collectors.toList());
            return ResponseResult.success(dataList);
        }
    }

    @Override
    @Transactional
    public ResponseResult add(MessageQueueDto request) {
        Long orgId = Objects.nonNull(request.getOrgId()) ? request.getOrgId() : CurrentUser.getOrganizationId();
        // 校验是否存在
        ResponseResult<GetRabbitMqQueueResponse> detailResult = rabbitMqHttpUtil.getByQueueName(request.getUniqueId());
        if (detailResult.isSuccess() && Objects.nonNull(detailResult.getData())) {
            return ResponseResult.error("队列已存在");
        }

        LocalDateTime now = LocalDateTime.now();
        MessageQueue messageQueue = BeanUtil.copyProperties(request, MessageQueue.class);
        messageQueue.setArguments(JSON.toJSONString(request.getArguments()));
        if (StringUtils.isEmpty(messageQueue.getUniqueId())) {
            messageQueue.setUniqueId(UUID.randomUUID().toString());
        }
        if (Objects.isNull(messageQueue.getOrgId())) {
            messageQueue.setOrgId(CurrentUser.getOrganizationId());
        }
        if (Objects.isNull(messageQueue.getUserId())) {
            messageQueue.setUserId(CurrentUser.getUserId());
        }
        if (Objects.isNull(messageQueue.getCreatedAt())) {
            messageQueue.setCreatedAt(now);
        }
        if (Objects.isNull(messageQueue.getUpdatedAt())) {
            messageQueue.setUpdatedAt(now);
        }
        if (request.getPersistence()) {
            // 持久化存储进入数据库
            messageQueue.setFixed(Objects.nonNull(request.getInit()) && request.getInit());
            messageQueueRepository.save(messageQueue);
        }
        // 在mq创建队列
        Map<String, Object> arguments = request.getArguments();
        if (Objects.isNull(arguments)) {
            arguments = new HashMap<>();
        }
        arguments.put("messageQueue", JSON.toJSONString(messageQueue));
        ResponseResult createResult = rabbitMqHttpUtil.createQueue(CreateRabbitmqQueueRequest.builder()
                .arguments(arguments)
                .auto_delete(false)
                .durable(request.getPersistence())
                .name(messageQueue.getUniqueId())
                .build());
        if (!createResult.isSuccess()) {
            throw new BizException("创建队列失败");
        }
        rabbitmqMqClient.addQueue(messageQueue.getUniqueId());

        return ResponseResult.success(messageQueue);
    }

    @Override
    @Transactional
    public ResponseResult delete(List<String> uniqueIdList) {
        if (CollectionUtils.isEmpty(uniqueIdList)) {
            return ResponseResult.success();
        }

        List<MessageQueue> queueList = messageQueueRepository
                .selectList(MessageQueueQuery.builder().uniqueIdList(uniqueIdList).build());
        for (MessageQueue queue : queueList) {
            if (Objects.nonNull(queue.getFixed()) && queue.getFixed()) {
                return ResponseResult.error("固定队列不能删除");
            }
        }

        ResponseResult<List<MessageQueue>> listResult = list(QueueListRequest.builder()
                .uniqueIdList(uniqueIdList)
                .build(), false);
        if (!listResult.isSuccess()) {
            return ResponseResult.success();
        }
        List<MessageQueue> removeDataList = listResult.getData();
        // 删除持久化在数据库的交换机、绑定数据
        messageQueueRepository.removeByUniqueIdList(uniqueIdList);
        messageBindRepository.removeByQueueUniqueIdList(removeDataList.stream().map(MessageQueue::getUniqueId)
                .collect(Collectors.toList()));

        // 删除rabbitmq数据
        for (String uniqueId : uniqueIdList) {
            ResponseResult result = rabbitMqHttpUtil.removeQueue(uniqueId);
            if (!result.isSuccess()) {
                throw new BizException("删除队列失败,队列唯一ID: " + uniqueId);
            }
            rabbitmqMqClient.deleteQueue(uniqueId);
        }

        return ResponseResult.success();
    }

    @Override
    public ResponseResult detail(String uniqueId, Boolean getDto) {
        ResponseResult<GetRabbitMqQueueResponse> result = rabbitMqHttpUtil.getByQueueName(uniqueId);
        if (!result.isSuccess()) {
            return ResponseResult.error("查询队列数据失败");
        }
        MessageQueue messageQueue = result.getData().getMessageQueue();
        if (Objects.isNull(getDto) || getDto) {
            MessageQueueDto dto = BeanUtil.copyProperties(messageQueue, MessageQueueDto.class, "arguments");
            dto.setArguments(JSON.parseObject(messageQueue.getArguments(), Map.class));
            return ResponseResult.success(dto);
        } else {
            return ResponseResult.success(messageQueue);
        }
    }

    @Override
    public ResponseResult sendMessage(QueueSendMessageRequest request) {
        rabbitmqMqClient.sendMessageDirectQueue(request.getQueueUniqueId(), request.getMessage());
        return ResponseResult.success();
    }

    @Override
    public ResponseResult messageList(QueueMessageListRequest request) {
        QueueMessageListResponse response = rabbitmqMqClient.getMessageList(request);
        return ResponseResult.success(response);
    }

    @Override
    public ResponseResult<Long> getOrgMessageInQueueTotal(Long orgId) {
        ResponseResult<List<GetRabbitMqQueueResponse>> result = rabbitMqHttpUtil.getQueueList();
        if (!result.isSuccess()) {
            return ResponseResult.error("查询队列列表数据失败");
        }
        List<String> queueUniqueIdList = result.getData().stream().map(x -> {
            MessageQueue messageQueue = x.getMessageQueue();
            MessageQueueDto dto = BeanUtil.copyProperties(messageQueue, MessageQueueDto.class, "arguments");
            dto.setArguments(JSON.parseObject(messageQueue.getArguments(), Map.class));
            return dto;
        }).filter(x -> {
            return x.getOrgId().equals(orgId);
        }).map(MessageQueueDto::getUniqueId).collect(Collectors.toList());
        Long total = rabbitmqMqClient.getQueueMessageTotal(queueUniqueIdList);
        return ResponseResult.success(total);
    }
}
