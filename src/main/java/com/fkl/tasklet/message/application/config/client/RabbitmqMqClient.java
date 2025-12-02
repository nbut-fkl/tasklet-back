package com.fkl.tasklet.message.application.config.client;

import com.alibaba.fastjson2.JSON;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.exception.BizException;
import com.fkl.tasklet.message.api.request.QueueMessageListRequest;
import com.fkl.tasklet.message.api.response.QueueMessageListResponse;
import com.fkl.tasklet.message.application.utils.RabbitMqHttpUtil;
import com.fkl.tasklet.message.domain.entity.MessageContent;
import com.fkl.tasklet.message.domain.entity.MessageExchange;
import com.fkl.tasklet.message.domain.entity.MqMessageEntity;
import com.fkl.tasklet.message.domain.repository.MessageContentRepository;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @author fkl
 * @since 2025/11/12 11:40
 */
@Component
@ConditionalOnProperty(name = "tasklet.mq.type", havingValue = "rabbitmq")
@Slf4j
public class RabbitmqMqClient implements MqClient {
    @Resource
    private RabbitTemplate rabbitTemplate;

    /*
     * exchangeUniqueId<routingKey,List<queueUniqueId>>  相同的routingKey可能绑定多个队列
     * */
    ConcurrentHashMap<String, ConcurrentHashMap<String, List<String>>> exchangeMap = new ConcurrentHashMap();

    /*
     * queueUniqueId、Link<message>
     * */
    ConcurrentHashMap<String, LinkedList<String>> queueMap = new ConcurrentHashMap<>();
    @Resource
    private MqClientPublic mqClientPublic;

    @Override
    public void sendMessage(String uniqueId, String routingKey, String message) {
        ConcurrentHashMap<String, List<String>> routingKeyMap = exchangeMap.get(uniqueId);
        if (Objects.nonNull(routingKeyMap)) {
            List<String> queueList = routingKeyMap.get(routingKey);
            if (CollectionUtils.isNotEmpty(queueList)) {
                for (String queueUniqueId : queueList) {
                    LinkedList<String> messageList = queueMap.get(queueUniqueId);
                    if (Objects.isNull(messageList)) {
                        messageList = new LinkedList<>();
                    }
                    MqMessageEntity mqMessageEntity = mqClientPublic.persistenceContent(uniqueId,
                            routingKey, message, null, null);
                    messageList.addLast(JSON.toJSONString(mqMessageEntity));
                    queueMap.put(queueUniqueId, messageList);
                }
            }
        }
        rabbitTemplate.convertAndSend(uniqueId, routingKey, message);
    }

    @Override
    public void sendMessageDirectQueue(String queueUniqueId, String message) {
        LinkedList<String> messageList = queueMap.get(queueUniqueId);
        if (Objects.isNull(messageList)) {
            messageList = new LinkedList<>();
        }
        MqMessageEntity mqMessageEntity = mqClientPublic.persistenceContent("",
                "", message, CurrentUser.getOrganizationId(), queueUniqueId);
        String dataStr = JSON.toJSONString(mqMessageEntity);
        messageList.addLast(dataStr);
        queueMap.put(queueUniqueId, messageList);
        rabbitTemplate.convertAndSend("", queueUniqueId, dataStr);
    }

    @Override
    public QueueMessageListResponse getMessageList(QueueMessageListRequest request) {
        QueueMessageListResponse response = QueueMessageListResponse.builder()
                .dataList(new ArrayList<>())
                .total(0L)
                .build();
        LinkedList<String> messageList = queueMap.get(request.getQueueUniqueId());
        if (CollectionUtils.isNotEmpty(messageList)) {
            response.setDataList(messageList.stream()
                    .skip((request.getPageNum() - 1) * request.getPageSize())
                    .limit(request.getPageSize())
                    .collect(Collectors.toList()));
            response.setTotal(Long.valueOf(messageList.size()));
        }

        return response;
    }

    @Override
    public Map<String, String> getQueueList(Set<String> exchangeUniqueIdAndRoutingKeyList) {
        Map<String, String> queueMap = new HashMap<>();
        for (String key : exchangeUniqueIdAndRoutingKeyList) {
            String[] split = key.split("_", 2);
            String exchangeUniqueId = split[0];
            String routingKey = split[1];
            ConcurrentHashMap<String, List<String>> routingKeyMap = exchangeMap.get(exchangeUniqueId);
            if (Objects.nonNull(routingKeyMap)) {
                List<String> queueList = routingKeyMap.get(routingKey);
                if (CollectionUtils.isNotEmpty(queueList)) {
                    for (String queueUniuqeId : queueList) {
                        queueMap.put(key, queueUniuqeId);
                    }
                }
            }
        }
        return queueMap;
    }

    @Override
    public void initMessage(String queueUniqueId, List<String> initList) {
        for (String message : initList) {
            LinkedList<String> messageList = queueMap.get(queueUniqueId);
            if (Objects.isNull(messageList)) {
                messageList = new LinkedList<>();
            }
            messageList.addLast(message);
            queueMap.put(queueUniqueId, messageList);
            rabbitTemplate.convertAndSend("", queueUniqueId, message);
        }
    }

    @Override
    public Long getQueueMessageTotal(List<String> queueUniqueIdList) {
        Long total = 0L;
        for (String queueUniqueId : queueUniqueIdList) {
            LinkedList<String> messageList = queueMap.get(queueUniqueId);
            if (CollectionUtils.isNotEmpty(messageList)) {
                total += messageList.size();
            }
        }
        return total;
    }

    public void addExchange(String exchangeUniqueId) {
        exchangeMap.put(exchangeUniqueId, new ConcurrentHashMap<>());
    }

    public void deleteExchange(String exchangeUniqueId) {
        exchangeMap.remove(exchangeUniqueId);
    }

    public void addQueue(String queueUniqueId) {
        queueMap.put(queueUniqueId, new LinkedList<>());
    }

    public void deleteQueue(String queueUniqueId) {
        queueMap.remove(queueUniqueId);
    }

    public void addBind(String exchangeUniqueId, String queueUniqueId, String routingKey) {
        ConcurrentHashMap<String, List<String>> routingKeyMap = exchangeMap.get(exchangeUniqueId);
        if (Objects.nonNull(routingKeyMap)) {
            List<String> queueList = routingKeyMap.get(routingKey);
            if (CollectionUtils.isEmpty(queueList)) {
                queueList = new ArrayList<>();
            }
            queueList.add(queueUniqueId);
            routingKeyMap.put(routingKey, queueList);
            exchangeMap.put(exchangeUniqueId, routingKeyMap);
        }
    }

    public void deleteBind(String exchangeUniqueId, String queueUniqueId, String routingKey) {
        ConcurrentHashMap<String, List<String>> routingKeyMap = exchangeMap.get(exchangeUniqueId);
        if (Objects.nonNull(routingKeyMap)) {
            List<String> queueList = routingKeyMap.get(routingKey);
            if (CollectionUtils.isNotEmpty(queueList)) {
                queueList.remove(queueUniqueId);
            }
            routingKeyMap.put(routingKey, queueList);
        }
        exchangeMap.put(exchangeUniqueId, routingKeyMap);
    }

    public void removeMessage(String queueName, String body) {
        LinkedList<String> messageList = queueMap.get(queueName);
        if (Objects.nonNull(messageList)) {
            boolean removed = messageList.removeFirstOccurrence(body);
            if (!removed) {
                messageList.poll();
            }
        }
    }
}
