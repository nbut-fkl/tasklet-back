package com.fkl.tasklet.message.application.config.listener;

import com.fkl.tasklet.common.enums.CachePrefixEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Component
@ConditionalOnProperty(name = "tasklet.mq.type", havingValue = "redis")
@Slf4j
public class RedisMessageAdapter implements MessageConsumerAdapter {

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    private final Map<String, Thread> consumerThreads = new ConcurrentHashMap<>();

    @Resource
    private MqListenerPublic mqListenerPublic;

    @Override
    public void startListening(String queueUniqueId, MessageHandler handler) {
        // 防重入
        if (consumerThreads.containsKey(queueUniqueId)) {
            log.debug("Consumer already running for queue: {}", queueUniqueId);
            return;
        }

        String physicalQueue = CachePrefixEnum.REDIS_MQ_QUEUE.getCode() + queueUniqueId;

        // 校验 key 合法性（避免空 key）
        if (physicalQueue == null || physicalQueue.isEmpty()) {
            throw new IllegalArgumentException("Invalid queue key: " + physicalQueue);
        }

        Thread thread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    // ⭐ 关键：设置合理的阻塞超时（如 5 秒）
                    String msg = redisTemplate.opsForList().rightPop(physicalQueue, Duration.ofSeconds(5));

                    String parseMessage = mqListenerPublic.parseMessage(msg, queueUniqueId);
                    if (Objects.nonNull(parseMessage)) {
                        handler.handleMessage(parseMessage);
                    }
                    // 如果 msg == null，说明 5 秒内无消息，继续下一轮

                } catch (Exception e) {
                    // ⚠️ 不要吞异常！记录日志，并短暂休眠避免异常风暴
                    if (!Thread.currentThread().isInterrupted()) {
                        log.error("Consumer error for Redis queue: {}, retrying in 1s", physicalQueue, e);
                        try {
                            Thread.sleep(1000); // 防止快速重试打爆日志或 Redis
                        } catch (InterruptedException ex) {
                            Thread.currentThread().interrupt();
                        }
                    }
                }
            }
            log.info("Consumer thread stopped for Redis queue: {}", physicalQueue);
        }, "RedisMQ-Consumer-" + queueUniqueId);

        thread.setDaemon(false); // 建议非 daemon，便于优雅停机控制
        thread.start();
        consumerThreads.put(queueUniqueId, thread);
    }

    @Override
    public void stopListening(String logicalQueueName) {
        Thread t = consumerThreads.remove(logicalQueueName);
        if (t != null) t.interrupt();
    }
}