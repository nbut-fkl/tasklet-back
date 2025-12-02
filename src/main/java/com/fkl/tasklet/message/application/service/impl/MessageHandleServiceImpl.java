package com.fkl.tasklet.message.application.service.impl;

import com.fkl.tasklet.common.config.cache.CacheValueClient;
import com.fkl.tasklet.common.enums.CachePrefixEnum;
import com.fkl.tasklet.common.enums.MessageRabbitMqExchangeTypeEnum;
import com.fkl.tasklet.common.enums.MessageRabbitMqQueueTypeEnum;
import com.fkl.tasklet.common.exception.BizException;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.dto.MessageBindDto;
import com.fkl.tasklet.message.api.dto.MessageExchangeDto;
import com.fkl.tasklet.message.api.dto.MessageQueueDto;
import com.fkl.tasklet.message.api.interfaces.MessageListener;
import com.fkl.tasklet.message.application.config.MqLifecycleConfig;
import com.fkl.tasklet.message.application.config.client.MqClient;
import com.fkl.tasklet.message.application.config.listener.MessageListenerAnnotationProcessor;
import com.fkl.tasklet.message.application.config.listener.TaskletMqMessageListener;
import com.fkl.tasklet.message.application.service.MessageBindService;
import com.fkl.tasklet.message.application.service.MessageExchangeService;
import com.fkl.tasklet.message.application.service.MessageHandleService;
import com.fkl.tasklet.message.application.service.MessageQueueService;
import com.fkl.tasklet.message.domain.entity.MessageBind;
import com.fkl.tasklet.message.domain.entity.MessageExchange;
import com.fkl.tasklet.message.domain.entity.MessageQueue;
import com.fkl.tasklet.notice.api.message.MessageRegisterConfigInterface;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * @author fkl
 * @since 2025/11/26 22:38
 */
@Component
@Slf4j
public class MessageHandleServiceImpl implements MessageHandleService {
    @Resource
    private MqClient mqClient;

    /*
     * 注册的监听器 queue、List<监听器列表>
     * */
    private Map<String, List<MessageListener>> listenerMap = new HashMap<>();

    @Override
    public Map<String, List<MessageListener>> getListenerMap() {
        return listenerMap;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult messageHandle(String message, String exchangeUniqueId, String routingKey) {
        mqClient.sendMessage(exchangeUniqueId, routingKey, message);
        return ResponseResult.success();
    }

    @Override
    public ResponseResult registerListener(MessageListener listener) {
        String listenerName = listener.getClass().getName();
        String queueUniqueId = listener.getQueueUniqueId();
        if (StringUtils.isEmpty(queueUniqueId)) {
            throw new BizException("监听器【" + listenerName + "】未指定队列");
        }
        listenerMap.computeIfAbsent(queueUniqueId, k -> new java.util.ArrayList<>());
        listenerMap.get(queueUniqueId).add(listener);
        log.info("监听器【{}】注册队列【{}】成功", listenerName, queueUniqueId);
        return ResponseResult.success();
    }

    /*
     * 队列监听例子
     * */
//    @TaskletMqMessageListener(queueUniqueId = "#{queueUniqueId}")
//    public void messageListener(String message) {
//        log.info("message模块，队列【{}】接收到消息【{}】", "#{queueUniqueId}", message);
//        List<MessageListener> listenerList = listenerMap.get("#{queueUniqueId}");
//        if (CollectionUtils.isNotEmpty(listenerList)) {
//            for (MessageListener messageListener : listenerList) {
//                String listenerName = messageListener.getClass().getName();
//                ResponseResult result = null;
//                try {
//                    result = messageListener.handle(message);
//                } catch (Exception e) {
//                    e.printStackTrace();
//                    log.error("监听器【{}】处理消息异常,异常原因【{}】", listenerName, e.getLocalizedMessage());
//                }
//                if (Objects.nonNull(result) && !result.isSuccess()) {
//                    log.error("监听器【{}】处理消息失败,失败原因【{}】", listenerName, result.getMessage());
//                }
//            }
//        } else {
//            log.warn("队列【{}】对应监听器为空", "#{queueUniqueId}");
//        }
//    }


    @Resource
    private MessageExchangeService messageExchangeService;
    @Resource
    private MessageQueueService messageQueueService;
    @Resource
    private MessageBindService messageBindService;
    @Resource
    private MqLifecycleConfig mqLifecycleConfig;
    @Resource
    @Lazy
    MessageListenerAnnotationProcessor messageListenerAnnotationProcessor;
    @Resource
    private MessageRegisterConfigInterface messageRegisterConfig;
    @Resource(name = "jobNoticeMessageListener")
    private MessageListener messageListener;
    @Resource
    private CacheValueClient<String, Map<Long, List<MessageBind>>> cacheValueClient;

    @Override
    public ResponseResult initOrgData(Long orgId, Long userId) {
        // 1.初始化exchange
        ResponseResult<MessageExchange> exchangeResult = messageExchangeService.add(MessageExchangeDto.builder()
                .orgId(orgId)
                .userId(userId)
                .name("tasklet-exchange-fixed")
                .remark("tasklet组织固定交换机")
                .type(MessageRabbitMqExchangeTypeEnum.DIRECT.getCode())
                .persistence(true)
                .init(true)
                .build());
        if (!exchangeResult.isSuccess()) {
            throw new BizException("初始化交换机数据失败");
        }
        // 2.初始化queue
        ResponseResult<MessageQueue> queueResult = messageQueueService.add(MessageQueueDto.builder()
                .orgId(orgId)
                .userId(userId)
                .name("tasklet-queue-fixed")
                .remark("tasklet组织固定队列")
                .type(MessageRabbitMqQueueTypeEnum.DEFAULT.getCode())
                .persistence(true)
                .init(true)
                .build());
        if (!queueResult.isSuccess()) {
            throw new BizException("初始化队列数据失败");
        }
        MessageExchange exchange = exchangeResult.getData();
        MessageQueue queue = queueResult.getData();
        // 3.初始化bind
        ResponseResult<MessageBind> bindResult = messageBindService.add(MessageBindDto.builder()
                .orgId(orgId)
                .userId(userId)
                .exchangeUniqueId(exchange.getUniqueId())
                .queueUniqueId(queue.getUniqueId())
                .routingKey("tasklet-fixed")
                .persistence(true)
                .init(true)
                .build());
        if (!bindResult.isSuccess()) {
            throw new BizException("初始化绑定数据失败");
        }
        MessageBind messageBind = bindResult.getData();

        // 进行监听和注册操作
        mqLifecycleConfig.addBindFixedData(Arrays.asList(messageBind));
        messageListenerAnnotationProcessor.addQueueListener(Arrays.asList(messageBind));
        messageRegisterConfig.registerListener(messageBind, messageListener);

//        Map<Long, List<MessageBind>> orgFixedBindMap = cacheValueClient.get(CachePrefixEnum.MESSAGE_FIXED_BIND.getCode());
//        List<MessageBind> fixedBindList = orgFixedBindMap.get(orgId);
//        if (CollectionUtils.isEmpty(fixedBindList)) {
//            fixedBindList = new ArrayList<>();
//        }
//        fixedBindList.add(messageBind);
//        orgFixedBindMap.put(orgId, fixedBindList);
//        cacheValueClient.put(CachePrefixEnum.MESSAGE_FIXED_BIND.getCode(), orgFixedBindMap);

        return ResponseResult.success();
    }

}
