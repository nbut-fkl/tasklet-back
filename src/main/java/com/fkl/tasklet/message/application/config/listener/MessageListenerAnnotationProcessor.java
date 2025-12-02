package com.fkl.tasklet.message.application.config.listener;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.interfaces.MessageListener;
import com.fkl.tasklet.message.application.config.client.LocalMqClient;
import com.fkl.tasklet.message.application.service.MessageHandleService;
import com.fkl.tasklet.message.domain.entity.MessageBind;
import com.fkl.tasklet.message.domain.query.MessageBindQuery;
import com.fkl.tasklet.message.domain.repository.MessageBindRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.LinkedBlockingQueue;


@Component
@Slf4j
public class MessageListenerAnnotationProcessor implements ApplicationContextAware {
    @Resource
    private ApplicationContext applicationContext;
    @Resource
    private MessageConsumerAdapter adapter; // Spring 会注入 Redis 或 RabbitMQ 的实现
    @Resource
    private MessageBindRepository messageBindRepository;

    @Resource
    private MessageHandleService messageHandleService;

    @PostConstruct
    public void init() {
        // 扫描所有带 @TaskletMqMessageListener 的 Bean 方法
        String[] beanNames = applicationContext.getBeanNamesForType(Object.class);
        for (String beanName : beanNames) {
            // 避免处理自身
            if (beanName.equals("messageListenerAnnotationProcessor")) {
                continue;
            }
            Object bean = applicationContext.getBean(beanName);
            Class<?> targetClass = AopUtils.getTargetClass(bean);
            Method[] methods = targetClass.getDeclaredMethods();
            for (Method method : methods) {
                if (method.isAnnotationPresent(TaskletMqMessageListener.class)) {
                    TaskletMqMessageListener ann = method.getAnnotation(TaskletMqMessageListener.class);
                    String queue = ann.queueUniqueId();

                    initQueue(queue);
                    // 创建 handler
                    MessageHandler handler = message -> {
                        try {
                            method.invoke(bean, message);
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    };
                    // 启动监听
                    adapter.startListening(queue, handler);
                }
            }
        }

        // 初始化固定监听的队列数据
        List<MessageBind> messageBinds = messageBindRepository.selectList(MessageBindQuery.builder().fixed(true).build());
        addQueueListener(messageBinds);
    }

    public void addQueueListener(List<MessageBind> messageBinds) {
        if (CollectionUtils.isNotEmpty(messageBinds)) {
            for (MessageBind messageBind : messageBinds) {
                String queue = messageBind.getQueueUniqueId();
                initQueue(queue);
                // 创建 handler
                MessageHandler handler = new MessageHandler() {
                    @Override
                    public void handleMessage(String message) {
                        log.info("message模块，队列【{}】接收到消息【{}】", queue, message);
                        List<MessageListener> listenerList = messageHandleService.getListenerMap().get(queue);
                        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(listenerList)) {
                            for (MessageListener messageListener : listenerList) {
                                String listenerName = messageListener.getClass().getName();
                                ResponseResult result = null;
                                try {
                                    result = messageListener.handle(message);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                    log.error("监听器【{}】处理消息异常,异常原因【{}】", listenerName, e.getLocalizedMessage());
                                }
                                if (Objects.nonNull(result) && !result.isSuccess()) {
                                    log.error("监听器【{}】处理消息失败,失败原因【{}】", listenerName, result.getMessage());
                                }
                            }
                        } else {
                            log.warn("队列【{}】对应监听器为空", queue);
                        }
                    }
                };
                // 启动监听
                adapter.startListening(queue, handler);
            }
        }
    }

    private void initQueue(String queueUniqueId) {
        LinkedBlockingQueue<String> queue = LocalMqClient.queueMap.get(queueUniqueId);
        if (Objects.isNull(queue)) {
            queue = new LinkedBlockingQueue<>();
            LocalMqClient.queueMap.put(queueUniqueId, queue);
        }
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }
}