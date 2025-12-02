package com.fkl.tasklet.message.application.config.listener;

import com.alibaba.fastjson2.JSON;
import com.fkl.tasklet.common.config.cache.CacheValueClient;
import com.fkl.tasklet.common.enums.CachePrefixEnum;
import com.fkl.tasklet.message.domain.entity.MqMessageEntity;
import com.fkl.tasklet.message.domain.repository.MessageContentRepository;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * @author fkl
 * @since 2025/11/23 16:47
 */
@Service
@Slf4j
public class MqListenerPublic {
    @Resource
    private MessageContentRepository messageContentRepository;

    @Value("${tasklet.mq.persistence:true}")
    private Boolean persistence;

    @Resource
    private CacheValueClient<String, String> cacheValueClient;

    public String parseMessage(String msg, String queueUniqueId) {
        String message = msg;
        if (StringUtils.isEmpty(msg)) {
            return message;
        }
        try {
            MqMessageEntity mqMessageEntity = JSON.parseObject(msg, MqMessageEntity.class);
            // 幂等校验
            if (StringUtils.isNotEmpty(cacheValueClient.get(CachePrefixEnum.REDIS_MQ_QUEUE.getCode()
                    + queueUniqueId + "_" + mqMessageEntity.getUniqueId()))) {
                log.error("消息重复消费：【" + mqMessageEntity + "】");
                return null;
            }
            cacheValueClient.put(CachePrefixEnum.REDIS_MQ_QUEUE.getCode() +
                            queueUniqueId + "_" + mqMessageEntity.getUniqueId(),
                    mqMessageEntity.getSendTime().toString(), 1, TimeUnit.HOURS);
            message = mqMessageEntity.getContent();
            if (persistence) {
                int ret = messageContentRepository.consumeContent(mqMessageEntity.getUniqueId(), queueUniqueId, LocalDateTime.now());
                if (ret <= 0) {
                    log.error("local中更新消息失败：【" + mqMessageEntity + "】");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getLocalizedMessage());
        }
        return message;
    }
}
