package com.fkl.tasklet.message.domain.repository;

import com.fkl.tasklet.message.domain.entity.MessageContent;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author fkl
 * @since 2025/11/23 16:16
 */
public interface MessageContentRepository {
    int insert(MessageContent messageContent);

    int consumeContent(String uniqueId, String queueUniqueId, LocalDateTime now);

    List<MessageContent> selectNotConsumed();

}
