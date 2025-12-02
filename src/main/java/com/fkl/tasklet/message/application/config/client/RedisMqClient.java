package com.fkl.tasklet.message.application.config.client;

import com.alibaba.fastjson2.JSON;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.enums.CachePrefixEnum;
import com.fkl.tasklet.common.exception.BizException;
import com.fkl.tasklet.message.api.request.QueueMessageListRequest;
import com.fkl.tasklet.message.api.response.QueueMessageListResponse;
import com.fkl.tasklet.message.application.utils.MessageBindFillUtil;
import com.fkl.tasklet.message.domain.entity.*;
import com.fkl.tasklet.message.domain.repository.MessageBindRepository;
import com.fkl.tasklet.message.domain.repository.MessageContentRepository;
import com.fkl.tasklet.message.domain.repository.MessageExchangeRepository;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author fkl
 * @since 2025/11/12 11:40
 */

@Component
@ConditionalOnProperty(name = "tasklet.mq.type", havingValue = "redis")
@Slf4j
public class RedisMqClient implements MqClient {
    @Resource
    private RedisTemplate<String, String> redisTemplate;
    @Resource
    private MqClientPublic mqClientPublic;

    @Override
    public void sendMessage(String uniqueId, String routingKey, String message) {
        ListOperations<String, String> redisQueue = redisTemplate.opsForList();

        String exchangeKey = CachePrefixEnum.REDIS_MQ_EXCHANGE.getCode() + uniqueId;
        if (!redisTemplate.hasKey(exchangeKey)) {
            throw new BizException("redis中交换机不存在：【" + uniqueId + "】");
        }

        List<String> bindList = redisQueue.range(exchangeKey, 0, -1);
        int i = 0;
        for (i = 0; i < bindList.size(); i++) {
            String bind = bindList.get(i);
            Binding binding = JSON.parseObject(bind, Binding.class);
            if (Objects.equals(routingKey, binding.getRoutingKey())) {
                MqMessageEntity mqMessageEntity = mqClientPublic.persistenceContent(uniqueId, routingKey,
                        message, null, null);
                // 向uniqueId发送消息
                redisQueue.leftPush(CachePrefixEnum.REDIS_MQ_QUEUE.getCode() +
                        binding.getQueueUniqueId(), JSON.toJSONString(mqMessageEntity));
                break;
            }
        }
        if (i == bindList.size()) {
            throw new BizException("redis中交换机未绑定,routingKey：【" + routingKey + "】");
        }
    }

    @Override
    public void sendMessageDirectQueue(String queueUniqueId, String message) {
        ListOperations<String, String> listOperations = redisTemplate.opsForList();
        MqMessageEntity mqMessageEntity = mqClientPublic.persistenceContent("", "",
                message, CurrentUser.getOrganizationId(), queueUniqueId);
        listOperations.leftPush(CachePrefixEnum.REDIS_MQ_QUEUE.getCode() + queueUniqueId, JSON.toJSONString(mqMessageEntity));
    }

    @Override
    public QueueMessageListResponse getMessageList(QueueMessageListRequest request) {
        ListOperations<String, String> listOperations = redisTemplate.opsForList();
        Long total = listOperations.size(CachePrefixEnum.REDIS_MQ_QUEUE.getCode());
        List<String> dataList = listOperations.range(CachePrefixEnum.REDIS_MQ_QUEUE.getCode() + request.getQueueUniqueId(),
                0, request.getPageNum() * request.getPageSize());
        return QueueMessageListResponse.builder()
                .dataList(dataList)
                .total(total)
                .build();

    }

    @Override
    public Map<String, String> getQueueList(Set<String> exchangeUniqueIdAndRoutingKeyList) {
        ListOperations<String, String> listOperations = redisTemplate.opsForList();

        Map<String, String> queueMap = new HashMap<>();
        for (String key : exchangeUniqueIdAndRoutingKeyList) {
            String[] split = key.split("_", 2);
            String exchangeUniqueId = split[0];
            String routingKey = split[1];

            List<String> bindList = listOperations.range(CachePrefixEnum.REDIS_MQ_EXCHANGE.getCode() +
                    exchangeUniqueId, 0, -1);

            if (CollectionUtils.isNotEmpty(bindList)) {
                for (String bindStr : bindList) {
                    Binding binding = JSON.parseObject(bindStr, Binding.class);
                    if (binding.getRoutingKey().equals(routingKey)) {
                        queueMap.put(key, binding.getQueueUniqueId());
                        break;
                    }
                }
            }
        }
        return queueMap;
    }

    @Override
    public void initMessage(String queueUniqueId, List<String> initList) {
        ListOperations<String, String> listOperations = redisTemplate.opsForList();
        listOperations.leftPushAll(CachePrefixEnum.REDIS_MQ_QUEUE.getCode() + queueUniqueId, initList);
    }

    @Override
    public Long getQueueMessageTotal(List<String> queueUniqueIdList) {
        Long total = 0L;
        ListOperations<String, String> listOperations = redisTemplate.opsForList();

        for (String queueUniqueId : queueUniqueIdList) {
            Long size = listOperations.size(CachePrefixEnum.REDIS_MQ_QUEUE.getCode() + queueUniqueId);
            if (Objects.nonNull(size)) {
                total += size;
            }
        }
        return total;
    }

    public void binding(String exchangeUniqueId, Binding binding) {
        String exchangeKey = CachePrefixEnum.REDIS_MQ_EXCHANGE.getCode() + exchangeUniqueId;
        redisTemplate.opsForList().leftPush(exchangeKey, JSON.toJSONString(binding));
    }

    public void unbind(String exchangeUniqueId, List<Binding> unbindList) {
        List<String> unBindKeyList = unbindList.stream().map(x -> {
            return x.getQueueUniqueId() + "_" + x.getRoutingKey();
        }).collect(Collectors.toList());

        String exchangeKey = CachePrefixEnum.REDIS_MQ_EXCHANGE.getCode() + exchangeUniqueId;
        ListOperations<String, String> listOperations = redisTemplate.opsForList();
        List<String> bindList = listOperations.range(exchangeKey, 0, -1);
        bindList = bindList.stream().filter(x -> {
            Binding data = JSON.parseObject(x, Binding.class);
            return !unBindKeyList.contains(data.getQueueUniqueId() + "_" + data.getRoutingKey());
        }).collect(Collectors.toList());
        redisTemplate.delete(exchangeKey);
        listOperations.leftPushAll(exchangeKey, bindList);
    }

    public void removeExchangeList(List<String> uniqueIdList) {
        for (String uniqueId : uniqueIdList) {
            redisTemplate.delete(CachePrefixEnum.REDIS_MQ_EXCHANGE.getCode() + uniqueId);
        }
    }

    public void removeQueueList(List<MessageQueue> removeDataList) {
        ListOperations<String, String> listOperations = redisTemplate.opsForList();

        MessageBindFillUtil.doFill(removeDataList);
        for (MessageQueue messageQueue : removeDataList) {
            List<MessageBind> bindList = messageQueue.getMessageBindList();
            for (MessageBind messageBind : bindList) {
                String exchangeKey = CachePrefixEnum.REDIS_MQ_EXCHANGE.getCode() + messageBind.getExchangeUniqueId();
                List<String> binds = listOperations.range(exchangeKey, 0, -1);
                if (CollectionUtils.isNotEmpty(binds)) {
                    binds.stream().map(x -> {
                        return JSON.parseObject(x, Binding.class);
                    }).filter(x -> {
                        return !Objects.equals(messageBind.getUniqueId(), x.getQueueUniqueId());
                    }).collect(Collectors.toList());
                }
            }
        }
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Binding {
        private String queueUniqueId;
        private String routingKey;
    }
}
