package com.fkl.tasklet.message.application.service.impl.queue;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson2.JSON;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.enums.CachePrefixEnum;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.dto.MessageQueueDto;
import com.fkl.tasklet.message.api.request.ExchangeListRequest;
import com.fkl.tasklet.message.api.request.QueueListRequest;
import com.fkl.tasklet.message.api.request.QueueMessageListRequest;
import com.fkl.tasklet.message.api.request.QueueSendMessageRequest;
import com.fkl.tasklet.message.api.response.QueueMessageListResponse;
import com.fkl.tasklet.message.application.config.client.RedisMqClient;
import com.fkl.tasklet.message.application.service.MessageQueueService;
import com.fkl.tasklet.message.domain.entity.MessageExchange;
import com.fkl.tasklet.message.domain.entity.MessageQueue;
import com.fkl.tasklet.message.domain.query.MessageQueueQuery;
import com.fkl.tasklet.message.domain.repository.MessageBindRepository;
import com.fkl.tasklet.message.domain.repository.MessageQueueRepository;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @author fkl
 * @since 2025/11/14 21:05
 */
@Service
@ConditionalOnProperty(name = "tasklet.mq.type", havingValue = "redis")
@Slf4j
public class RedisQueueServiceImpl implements MessageQueueService {
    @Resource
    private MessageQueueRepository messageQueueRepository;
    @Resource
    private MessageBindRepository messageBindRepository;
    @Resource
    private RedisTemplate<String, MessageQueue> redisTemplate;
    @Resource
    private RedisMqClient redisMqClient;

    @Override
    public ResponseResult list(QueueListRequest request, Boolean getDto) {
        Long orgId = Objects.nonNull(request.getOrgId()) ? request.getOrgId() : CurrentUser.getOrganizationId();

        HashOperations<String, String, MessageQueue> hashOperations = redisTemplate.opsForHash();
        Map<String, MessageQueue> queueMap = hashOperations
                .entries(CachePrefixEnum.REDIS_MQ_ORG_QUEUE_LIST.getCode() + orgId);

        if (Objects.isNull(getDto) || getDto) {
            List<MessageQueueDto> dataList = queueMap.values().stream().map(x -> {
                MessageQueueDto dto = BeanUtil.copyProperties(x, MessageQueueDto.class, "arguments");
                dto.setArguments(JSON.parseObject(x.getArguments(), Map.class));
                return dto;
            }).filter(x -> {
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
            List<MessageQueue> dataList = queueMap.values().stream().filter(x -> {
                if (StringUtils.isNotEmpty(request.getName())) {
                    return x.getName().contains(request.getName());
                }
                if (CollectionUtils.isNotEmpty(request.getUniqueIdList())) {
                    return request.getUniqueIdList().contains(x.getUniqueId());
                }
                return true;
            }).collect(Collectors.toList());
            return ResponseResult.success(dataList);
        }
    }

    @Override
    @Transactional
    public ResponseResult add(MessageQueueDto request) {
        Long orgId = Objects.isNull(request.getOrgId()) ? CurrentUser.getOrganizationId() : request.getOrgId();

        HashOperations<String, String, MessageQueue> hashOperations = redisTemplate.opsForHash();
        Map<String, MessageQueue> queueMap = hashOperations.entries(CachePrefixEnum.REDIS_MQ_ORG_QUEUE_LIST.getCode() + orgId);
        if (Objects.nonNull(queueMap.get(request.getUniqueId()))) {
            return ResponseResult.error("队列已存在");
        }

        LocalDateTime now = LocalDateTime.now();
        MessageQueue messageQueue = BeanUtil.copyProperties(request, MessageQueue.class);
        messageQueue.setArguments(JSON.toJSONString(request.getArguments()));
        if (StringUtils.isEmpty(messageQueue.getUniqueId())) {
            messageQueue.setUniqueId(UUID.randomUUID().toString());
        }
        if (Objects.isNull(messageQueue.getOrgId())) {
            messageQueue.setOrgId(orgId);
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
        // 存储进入redis
        queueMap.put(messageQueue.getUniqueId(), messageQueue);
        hashOperations.putAll(CachePrefixEnum.REDIS_MQ_ORG_QUEUE_LIST.getCode() + orgId, queueMap);

        return ResponseResult.success(messageQueue);
    }

    @Override
    @Transactional
    public ResponseResult delete(List<String> uniqueIdList) {
        Long orgId = CurrentUser.getOrganizationId();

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
        // 删除数据库的交换机和绑定数据
        messageQueueRepository.removeByUniqueIdList(uniqueIdList);
        messageBindRepository.removeByQueueUniqueIdList(removeDataList.stream().map(MessageQueue::getUniqueId)
                .collect(Collectors.toList()));

        // 删除redis中的数据
        HashOperations<String, String, MessageQueue> hashOperations = redisTemplate.opsForHash();
        Map<String, MessageQueue> exchangeMap = hashOperations.entries(CachePrefixEnum.REDIS_MQ_ORG_QUEUE_LIST.getCode() + orgId);
        if (Objects.nonNull(exchangeMap)) {
            for (String uniqueId : uniqueIdList) {
                exchangeMap.remove(uniqueId);
            }
        }
        redisTemplate.delete(CachePrefixEnum.REDIS_MQ_ORG_QUEUE_LIST.getCode() + orgId);
        hashOperations.putAll(CachePrefixEnum.REDIS_MQ_ORG_QUEUE_LIST.getCode() + orgId, exchangeMap);

        redisMqClient.removeQueueList(removeDataList);

        return ResponseResult.success();
    }

    @Override
    public ResponseResult detail(String uniqueId, Boolean getDto) {
        Long orgId = CurrentUser.getOrganizationId();

        HashOperations<String, String, MessageQueue> hashOperations = redisTemplate.opsForHash();
        Map<String, MessageQueue> exchangeMap = hashOperations.entries(CachePrefixEnum.REDIS_MQ_ORG_QUEUE_LIST.getCode() + orgId);

        MessageQueue messageQueue = exchangeMap.get(uniqueId);
        if (Objects.isNull(getDto) || getDto) {
            MessageQueueDto dto = BeanUtil.copyProperties(messageQueue, MessageQueueDto.class);
            dto.setArguments(JSON.parseObject(messageQueue.getArguments(), Map.class));
            return ResponseResult.success(dto);
        } else {
            return ResponseResult.success(messageQueue);
        }
    }

    @Override
    public ResponseResult sendMessage(QueueSendMessageRequest request) {
        redisMqClient.sendMessageDirectQueue(request.getQueueUniqueId(), request.getMessage());
        return ResponseResult.success();
    }

    @Override
    public ResponseResult messageList(QueueMessageListRequest request) {
        QueueMessageListResponse response = redisMqClient.getMessageList(request);
        return ResponseResult.success(response);
    }

    @Override
    public ResponseResult<Long> getOrgMessageInQueueTotal(Long orgId) {
        HashOperations<String, String, MessageQueue> hashOperations = redisTemplate.opsForHash();
        Map<String, MessageQueue> queueMap = hashOperations.entries(CachePrefixEnum.REDIS_MQ_ORG_QUEUE_LIST.getCode() + orgId);
        Long total = redisMqClient.getQueueMessageTotal(queueMap.values().stream()
                .map(MessageQueue::getUniqueId).collect(Collectors.toList()));
        return ResponseResult.success(total);
    }
}
