package com.fkl.tasklet.message.application.config.listener;

import com.fkl.tasklet.message.application.config.client.LocalMqClient;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;

@Component
@ConditionalOnProperty(name = "tasklet.mq.type", havingValue = "local")
@Slf4j
public class LocalMemoryMessageAdapter implements MessageConsumerAdapter {

    // 逻辑队列名 -> 消费线程
    private final Map<String, Thread> consumerThreads = new ConcurrentHashMap<>();

    @Resource
    private MqListenerPublic mqListenerPublic;

    @PostConstruct
    private void init() {
        // 从数据库读取加载进入队列
    }

    @Override
    public void startListening(String queueUniqueId, MessageHandler handler) {
        // 如果已有监听，避免重复启动
        if (consumerThreads.containsKey(queueUniqueId)) {
            return;
        }
        LinkedBlockingQueue<String> queue = LocalMqClient.queueMap.get(queueUniqueId);
        Thread thread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    String msg = queue.take();
                    String parseMessage = mqListenerPublic.parseMessage(msg, queueUniqueId);
                    if (Objects.nonNull(parseMessage)) {
                        handler.handleMessage(parseMessage);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    log.error("Error handling message in queue: " + queueUniqueId, e);
                }
            }
        }, "LocalMQ-Consumer-" + queueUniqueId);

        thread.setDaemon(true);
        thread.start();
        consumerThreads.put(queueUniqueId, thread);
    }

    @Override
    public void stopListening(String logicalQueueName) {
        Thread t = consumerThreads.remove(logicalQueueName);
        if (t != null) {
            t.interrupt();
        }
    }
}