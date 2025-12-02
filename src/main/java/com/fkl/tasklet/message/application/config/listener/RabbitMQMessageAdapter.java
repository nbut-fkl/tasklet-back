package com.fkl.tasklet.message.application.config.listener;

import com.fkl.tasklet.message.application.config.client.RabbitmqMqClient;
import jakarta.annotation.Resource;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.amqp.rabbit.listener.api.ChannelAwareMessageListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Component
@ConditionalOnProperty(name = "tasklet.mq.type", havingValue = "rabbitmq")
public class RabbitMQMessageAdapter implements MessageConsumerAdapter {

    @Resource
    private RabbitmqMqClient rabbitmqMqClient;

    @Resource
    private ConnectionFactory connectionFactory;

    // 存储 queueName -> container 的映射，用于后续停止
    private final ConcurrentHashMap<String, SimpleMessageListenerContainer> containers = new ConcurrentHashMap<>();

    @Resource
    private MqListenerPublic mqListenerPublic;

    @Override
    public void startListening(String queueUniqueId, MessageHandler handler) {
        // 避免重复监听
        if (containers.containsKey(queueUniqueId)) {
            return;
        }

        SimpleMessageListenerContainer container = new SimpleMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.setQueueNames(queueUniqueId); // 设置要监听的队列
        container.setMessageListener((ChannelAwareMessageListener) (message, channel) -> {
            try {
                String body = new String(message.getBody(), StandardCharsets.UTF_8);
                String parseMessage = mqListenerPublic.parseMessage(body, queueUniqueId);
                if (Objects.nonNull(parseMessage)) {
                    rabbitmqMqClient.removeMessage(queueUniqueId, body);
                    handler.handleMessage(parseMessage);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        // 根据你的配置调整
        container.setAcknowledgeMode(org.springframework.amqp.core.AcknowledgeMode.AUTO); // 或 MANUAL
        container.setConcurrentConsumers(1);
        container.setMaxConcurrentConsumers(1);

        // 启动容器
        container.start();

        // 缓存以便后续 stop
        containers.put(queueUniqueId, container);
    }

    @Override
    public void stopListening(String queueName) {
        SimpleMessageListenerContainer container = containers.remove(queueName);
        if (container != null) {
            try {
                container.stop();
            } catch (Exception e) {
                // log error
            }
        }
    }
}