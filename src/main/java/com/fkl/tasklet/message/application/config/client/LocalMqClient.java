package com.fkl.tasklet.message.application.config.client;

import com.alibaba.fastjson2.JSON;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.enums.CachePrefixEnum;
import com.fkl.tasklet.common.exception.BizException;
import com.fkl.tasklet.message.api.request.QueueListRequest;
import com.fkl.tasklet.message.api.request.QueueMessageListRequest;
import com.fkl.tasklet.message.api.response.QueueMessageListResponse;
import com.fkl.tasklet.message.application.service.MessageBindService;
import com.fkl.tasklet.message.application.utils.MessageBindFillUtil;
import com.fkl.tasklet.message.domain.entity.*;
import com.fkl.tasklet.message.domain.repository.MessageContentRepository;
import com.fkl.tasklet.message.domain.repository.MessageExchangeRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.stream.Collectors;

/**
 * @author fkl
 * @since 2025/11/12 11:40
 */
@Component
@ConditionalOnProperty(name = "tasklet.mq.type", havingValue = "local")
@Slf4j
public class LocalMqClient implements MqClient {
    /*
     * exchange-routingKey-queue映射
     * */
    private final ConcurrentHashMap<String, List<Binding>> exchangeMap = new ConcurrentHashMap<>();
    /*
     * 队列名称-消息队列
     * */
    public static final Map<String, LinkedBlockingQueue<String>> queueMap = new ConcurrentHashMap<>();
    @Resource
    private MqClientPublic mqClientPublic;

    public void sendMessage(String uniqueId, String routingKey, String message) {
        List<Binding> bindingList = exchangeMap.get(uniqueId);
        if (CollectionUtils.isEmpty(bindingList)) {
            throw new BizException("local中交换机不存在：【" + uniqueId + "】");
        }
        int i = 0;
        for (i = 0; i < bindingList.size(); i++) {
            Binding binding = bindingList.get(i);
            if (binding.getRoutingKey().equals(routingKey)) {
                LinkedBlockingQueue<String> queue = queueMap.get(binding.getQueueUniqueId());
                if (Objects.nonNull(queue)) {
                    MqMessageEntity mqMessageEntity = mqClientPublic.persistenceContent(uniqueId, routingKey,
                            message, null, null);
                    queue.offer(JSON.toJSONString(mqMessageEntity));
                }
                break;
            }
        }
        if (i == bindingList.size()) {
            log.error("local中交换机不存在路由：【" + routingKey + "】对应的交换机");
        }
    }

    @Override
    public void sendMessageDirectQueue(String queueUniqueId, String message) {
        LinkedBlockingQueue<String> queue = queueMap.get(queueUniqueId);
        if (Objects.nonNull(queue)) {
            MqMessageEntity mqMessageEntity = mqClientPublic
                    .persistenceContent("", "", message, CurrentUser.getOrganizationId(), queueUniqueId);
            queue.offer(JSON.toJSONString(mqMessageEntity));
            return;
        }
        log.error("local中不存在队列：【" + queueUniqueId + "】");
    }

    @Override
    public QueueMessageListResponse getMessageList(QueueMessageListRequest request) {
        LinkedBlockingQueue<String> queue = queueMap.get(request.getQueueUniqueId());
        QueueMessageListResponse response = QueueMessageListResponse.builder()
                .dataList(new ArrayList<>())
                .total(0L)
                .build();
        if (Objects.nonNull(queue)) {
            List<String> allDataList = new ArrayList<>(queue);
            response.setTotal(Long.valueOf(allDataList.size()));
            response.setDataList(allDataList.stream()
                    .skip((request.getPageNum() - 1) * request.getPageSize())
                    .limit(request.getPageSize())
                    .collect(Collectors.toList()));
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
            List<Binding> bindings = exchangeMap.get(exchangeUniqueId);
            if (CollectionUtils.isNotEmpty(bindings)) {
                for (Binding binding : bindings) {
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
        LinkedBlockingQueue<String> queueList = queueMap.get(queueUniqueId);
        if (Objects.isNull(queueList)) {
            queueList = new LinkedBlockingQueue<>();
        }
        for (String message : initList) {
            queueList.offer(message);
        }
    }

    @Override
    public Long getQueueMessageTotal(List<String> queueUniqueIdList) {
        Long total = 0L;
        for (String queueUniqueId : queueUniqueIdList) {
            LinkedBlockingQueue<String> queue = queueMap.get(queueUniqueId);
            if (Objects.nonNull(queue)) {
                total += queue.size();
            }
        }
        return total;
    }

    public void removeExchangeList(List<String> uniqueIdList) {
        for (String uniqueId : uniqueIdList) {
            exchangeMap.remove(uniqueId);
        }
    }

    public void removeQueueList(List<MessageQueue> removeDataList) {
        MessageBindFillUtil.doFill(removeDataList);

        for (MessageQueue messageQueue : removeDataList) {
            List<MessageBind> bindList = messageQueue.getMessageBindList();
            for (MessageBind messageBind : bindList) {
                List<Binding> bindings = exchangeMap.get(messageBind.getExchangeUniqueId());
                if (CollectionUtils.isNotEmpty(bindings)) {
                    bindings = bindings.stream().filter(x -> {
                        return !Objects.equals(messageBind.getUniqueId(), x.getQueueUniqueId());
                    }).collect(Collectors.toList());
                    exchangeMap.put(messageBind.getExchangeUniqueId(), bindings);
                }
            }
        }
    }

    public void binding(String exchangeUniqueId, Binding binding) {
        List<Binding> bindings = exchangeMap.get(exchangeUniqueId);
        if (CollectionUtils.isEmpty(bindings)) {
            bindings = new ArrayList<>();
        }
        bindings.add(binding);
        exchangeMap.put(exchangeUniqueId, bindings);

        LinkedBlockingQueue<String> queue = queueMap.get(binding.getQueueUniqueId());
        if (Objects.isNull(queue)) {
            queue = new LinkedBlockingQueue<>();
            queueMap.put(binding.getQueueUniqueId(), queue);
        }
    }

    public void unbind(String exchangeUniqueId, List<Binding> unbindList) {
        List<String> unBindKeyList = unbindList.stream().map(x -> {
            return x.getQueueUniqueId() + "_" + x.getRoutingKey();
        }).collect(Collectors.toList());

        List<Binding> bindings = exchangeMap.get(exchangeUniqueId);
        bindings = bindings.stream().filter(x -> {
            String key = x.getQueueUniqueId() + "_" + x.getRoutingKey();
            return !unBindKeyList.contains(key);
        }).collect(Collectors.toList());
        exchangeMap.put(exchangeUniqueId, bindings);
    }

    public void addExchange(String exchangeUniqueId) {
        exchangeMap.put(exchangeUniqueId, new ArrayList<>());
    }

    public void addQueue(String queueUniqueId) {
        queueMap.put(queueUniqueId, new LinkedBlockingQueue<>());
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
