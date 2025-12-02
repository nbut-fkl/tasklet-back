package com.fkl.tasklet.message.application.config.client;

import com.fkl.tasklet.common.config.cache.CacheValueClient;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.enums.CachePrefixEnum;
import com.fkl.tasklet.message.domain.entity.MessageContent;
import com.fkl.tasklet.message.domain.entity.MqMessageEntity;
import com.fkl.tasklet.message.domain.repository.MessageContentRepository;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * @author fkl
 * @since 2025/11/23 16:41
 */
@Service
@Slf4j
public class MqClientPublic {
    @Resource
    private MessageContentRepository messageContentRepository;

    @Value("${tasklet.mq.persistence:true}")
    private Boolean persistence;

    @Resource
    private CacheValueClient<String, Integer> cacheValueClient;

    MqMessageEntity persistenceContent(String exchangeUniqueId, String routingKey,
                                       String message, Long orgId, String queueUniqueId) {
        if (Objects.isNull(orgId)) {
            orgId = Long.valueOf(cacheValueClient.get(CachePrefixEnum.EXCHANGE_ORG_ID_BIND.getCode() + exchangeUniqueId));
        }
        // 记录今日发送消息的数量
        cacheValueClient.increment(CachePrefixEnum.MESSAGE_SEND_TOTAL.getCode() + orgId + "_" + LocalDate.now().toString());

        LocalDateTime now = LocalDateTime.now();
        MqMessageEntity mqMessageEntity = MqMessageEntity.builder()
                .uniqueId(UUID.randomUUID().toString())
                .exchangeUniqueId(exchangeUniqueId)
                .routingKey(routingKey)
                .sendTime(now)
                .content(message)
                .build();
        if (persistence) {
            MessageContent messageContent = MessageContent.builder()
                    .uniqueId(mqMessageEntity.getUniqueId())
                    .orgId(orgId)
                    .exchangeUniqueId(exchangeUniqueId)
                    .queueUniqueId(queueUniqueId)
                    .routingKey(routingKey)
                    .content(message)
                    .consume(false)
                    .retryNumber(0)
                    .createdAt(now)
                    .updatedAt(now)
                    .build();
            int ret = messageContentRepository.insert(messageContent);
            if (ret <= 0) {
                log.error("local中插入消息失败：【" + messageContent + "】");
            }
        }
        return mqMessageEntity;
    }
}
