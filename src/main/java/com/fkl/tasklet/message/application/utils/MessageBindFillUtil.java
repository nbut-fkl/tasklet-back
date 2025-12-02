package com.fkl.tasklet.message.application.utils;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.common.utils.SpringContextUtil;
import com.fkl.tasklet.message.api.dto.MessageBindDto;
import com.fkl.tasklet.message.api.dto.MessageExchangeDto;
import com.fkl.tasklet.message.api.request.BindListRequest;
import com.fkl.tasklet.message.api.request.ExchangeListRequest;
import com.fkl.tasklet.message.application.service.MessageBindService;
import com.fkl.tasklet.message.application.service.MessageExchangeService;
import com.fkl.tasklet.message.application.service.MessageQueueService;
import com.fkl.tasklet.message.domain.entity.MessageBind;
import com.fkl.tasklet.message.domain.entity.MessageExchange;
import com.fkl.tasklet.message.domain.entity.MessageQueue;
import com.fkl.tasklet.message.domain.query.MessageBindQuery;
import com.fkl.tasklet.message.domain.query.MessageExchangeQuery;
import com.fkl.tasklet.message.domain.query.MessageQueueQuery;
import com.fkl.tasklet.message.domain.repository.MessageBindRepository;
import com.fkl.tasklet.message.domain.repository.MessageExchangeRepository;
import com.fkl.tasklet.message.domain.repository.MessageQueueRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author fkl
 * @since 2025/11/15 1:57
 */
public class MessageBindFillUtil<T> {

    public static void doFill(MessageBind messageBind) {
        Boolean persistence = SpringContextUtil.getProperty("tasklet.mq.persistence", false, Boolean.class);

        if (persistence) {
            MessageExchangeRepository messageExchangeRepository = SpringContextUtil.getBean(MessageExchangeRepository.class);
            MessageQueueRepository messageQueueRepository = SpringContextUtil.getBean(MessageQueueRepository.class);

            MessageQueue messageQueue = messageQueueRepository.selectOne(MessageQueueQuery.builder()
                    .uniqueIdList(Arrays.asList(messageBind.getQueueUniqueId()))
                    .build());
            MessageExchange messageExchange = messageExchangeRepository.selectOne(MessageExchangeQuery.builder()
                    .uniqueIdList(Arrays.asList(messageBind.getExchangeUniqueId()))
                    .build());
            messageBind.setMessageExchange(messageExchange);
            messageBind.setMessageQueue(messageQueue);
        } else {
            MessageExchangeService exchangeService = SpringContextUtil.getBean(MessageExchangeService.class);
            MessageQueueService messageQueueService = SpringContextUtil.getBean(MessageQueueService.class);

            ResponseResult<MessageExchange> exchangeResult = exchangeService.detail(messageBind.getExchangeUniqueId(), false);
            ResponseResult<MessageQueue> queueResult = messageQueueService.detail(messageBind.getQueueUniqueId(), false);
            if (exchangeResult.isSuccess()) {
                messageBind.setMessageExchange((exchangeResult.getData()));
            }
            if (queueResult.isSuccess()) {
                messageBind.setMessageQueue(queueResult.getData());
            }
        }
    }

    public static void doFill(MessageQueue messageQueue) {
        Boolean persistence = SpringContextUtil.getProperty("tasklet.mq.persistence", false, Boolean.class);

        if (persistence) {
            MessageBindRepository messageBindRepository = SpringContextUtil.getBean(MessageBindRepository.class);
            MessageExchangeRepository messageExchangeRepository = SpringContextUtil.getBean(MessageExchangeRepository.class);

            List<MessageBind> bindList = messageBindRepository.selectList(MessageBindQuery.builder()
                    .queueUniqueIdList(Arrays.asList(messageQueue.getUniqueId()))
                    .build());
            Map<String, MessageExchange> messageExchangeMap = messageExchangeRepository.selectList(MessageExchangeQuery.builder()
                    .uniqueIdList(bindList.stream().map(MessageBind::getExchangeUniqueId).collect(Collectors.toList()))
                    .build()).stream().collect(Collectors.toMap(key -> key.getUniqueId(), value -> value));

            bindList.forEach(bind -> {
                MessageExchange messageExchange = messageExchangeMap.get(bind.getExchangeUniqueId());
                if (Objects.nonNull(messageExchange)) {
                    bind.setMessageExchange(messageExchange);
                    bind.setMessageQueue(messageQueue);
                }
            });
            messageQueue.setMessageBindList(bindList);
        } else {
            MessageBindService messageBindService = SpringContextUtil.getBean(MessageBindService.class);
            MessageExchangeService messageExchangeService = SpringContextUtil.getBean(MessageExchangeService.class);

            ResponseResult<List<MessageBind>> bindResult = messageBindService.list(BindListRequest.builder()
                    .queueUniqueId(messageQueue.getUniqueId())
                    .build(), false);
            if (!bindResult.isSuccess()) {
                return;
            }
            List<MessageBind> bindList = bindResult.getData();
            ResponseResult<List<MessageExchange>> exchangeResult = messageExchangeService
                    .list(ExchangeListRequest.builder()
                            .uniqueIdList(bindList.stream().map(MessageBind::getExchangeUniqueId)
                                    .collect(Collectors.toList()))
                            .build(), false);
            if (!exchangeResult.isSuccess()) {
                return;
            }
            Map<String, MessageExchange> messageExchangeMap = exchangeResult.getData()
                    .stream().collect(Collectors.toMap(key -> key.getUniqueId(), value -> value));

            bindList.forEach(bind -> {
                MessageExchange messageExchange = messageExchangeMap.get(bind.getExchangeUniqueId());
                if (Objects.nonNull(messageExchange)) {
                    bind.setMessageExchange(messageExchange);
                    bind.setMessageQueue(messageQueue);
                }
            });
            messageQueue.setMessageBindList(bindList);
        }
    }

    public static void doFill(MessageExchange messageExchange) {
        MessageBindRepository messageBindRepository = SpringContextUtil.getBean(MessageBindRepository.class);
        MessageQueueRepository messageQueueRepository = SpringContextUtil.getBean(MessageQueueRepository.class);

        List<MessageBind> bindList = messageBindRepository.selectList(MessageBindQuery.builder()
                .exchangeUniuqeIdList(Arrays.asList(messageExchange.getUniqueId()))
                .build());
        Map<String, MessageQueue> queueMap = messageQueueRepository.selectList(MessageQueueQuery.builder()
                .uniqueIdList(bindList.stream().map(MessageBind::getQueueUniqueId).collect(Collectors.toList()))
                .build()).stream().collect(Collectors.toMap(key -> key.getUniqueId(), value -> value));

        bindList.forEach(bind -> {
            MessageQueue messageQueue = queueMap.get(bind.getQueueUniqueId());
            if (Objects.nonNull(messageQueue)) {
                bind.setMessageExchange(messageExchange);
                bind.setMessageQueue(messageQueue);
            }
        });
        messageExchange.setMessageBindList(bindList);
    }

    public static void doFill(List<?> dataList) {
        MessageBindRepository messageBindRepository = SpringContextUtil.getBean(MessageBindRepository.class);
        MessageQueueRepository messageQueueRepository = SpringContextUtil.getBean(MessageQueueRepository.class);
        MessageExchangeRepository messageExchangeRepository = SpringContextUtil.getBean(MessageExchangeRepository.class);

        if (CollectionUtils.isEmpty(dataList)) {
            return;
        }
        if (dataList.get(0) instanceof MessageQueue) {
            @SuppressWarnings("unchecked")
            List<MessageQueue> queueList = (List<MessageQueue>) (List<?>) dataList;

            List<MessageBind> messageBinds = messageBindRepository.selectList(MessageBindQuery.builder()
                    .queueUniqueIdList(queueList.stream().map(MessageQueue::getUniqueId).collect(Collectors.toList()))
                    .build());
            Map<String, List<MessageBind>> bindMap = messageBinds.stream().collect(Collectors.groupingBy(MessageBind::getQueueUniqueId));

            Map<String, MessageExchange> messageExchangeMap = messageExchangeRepository.selectList(MessageExchangeQuery.builder()
                    .uniqueIdList(messageBinds.stream().map(MessageBind::getExchangeUniqueId).collect(Collectors.toList()))
                    .build()).stream().collect(Collectors.toMap(key -> key.getUniqueId(), value -> value));

            queueList.forEach(queue -> {
                List<MessageBind> bindList = bindMap.get(queue.getUniqueId());
                if (CollectionUtils.isNotEmpty(bindList)) {
                    bindList.forEach(bind -> {
                        MessageExchange messageExchange = messageExchangeMap.get(bind.getExchangeUniqueId());
                        bind.setMessageExchange(Objects.nonNull(messageExchange) ? messageExchange : null);
                        bind.setMessageQueue(queue);
                    });
                } else {
                    bindList = new ArrayList<>();
                }
                queue.setMessageBindList(bindList);
            });

        } else if (dataList.get(0) instanceof MessageExchange) {
            @SuppressWarnings("unchecked")
            List<MessageExchange> exchangeList = (List<MessageExchange>) (List<?>) dataList;

            List<MessageBind> messageBinds = messageBindRepository.selectList(MessageBindQuery.builder()
                    .exchangeUniuqeIdList(exchangeList.stream().map(MessageExchange::getUniqueId).collect(Collectors.toList()))
                    .build());
            Map<String, List<MessageBind>> bindMap = messageBinds.stream().collect(Collectors.groupingBy(MessageBind::getExchangeUniqueId));

            Map<String, MessageQueue> messageQueueMap = messageQueueRepository.selectList(MessageQueueQuery.builder()
                    .uniqueIdList(messageBinds.stream().map(MessageBind::getQueueUniqueId).collect(Collectors.toList()))
                    .build()).stream().collect(Collectors.toMap(key -> key.getUniqueId(), value -> value));

            exchangeList.forEach(exchange -> {
                List<MessageBind> bindList = bindMap.get(exchange.getUniqueId());
                if (CollectionUtils.isNotEmpty(bindList)) {
                    bindList.forEach(bind -> {
                        MessageQueue messageQueue = messageQueueMap.get(bind.getQueueUniqueId());
                        bind.setMessageQueue(Objects.nonNull(messageQueue) ? messageQueue : null);
                        bind.setMessageExchange(exchange);
                    });
                } else {
                    bindList = new ArrayList<>();
                }
                exchange.setMessageBindList(bindList);
            });
        } else if (dataList.get(0) instanceof MessageBind) {
            @SuppressWarnings("unchecked")
            List<MessageBind> bindList = (List<MessageBind>) (List<?>) dataList;

            Map<String, MessageQueue> queueMap = messageQueueRepository.selectList(MessageQueueQuery.builder()
                    .uniqueIdList(bindList.stream().map(MessageBind::getQueueUniqueId).collect(Collectors.toList()))
                    .build()).stream().collect(Collectors.toMap(key -> key.getUniqueId(), value -> value));
            Map<String, MessageExchange> exchangeMap = messageExchangeRepository.selectList(MessageExchangeQuery.builder()
                    .uniqueIdList(bindList.stream().map(MessageBind::getExchangeUniqueId).collect(Collectors.toList()))
                    .build()).stream().collect(Collectors.toMap(key -> key.getUniqueId(), value -> value));

            bindList.forEach(bind -> {
                bind.setMessageQueue(queueMap.get(bind.getQueueUniqueId()));
                bind.setMessageExchange(exchangeMap.get(bind.getExchangeUniqueId()));
            });

        }
    }

}
