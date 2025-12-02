package com.fkl.tasklet.message.domain.repository;

import com.fkl.tasklet.message.domain.entity.MessageQueue;
import com.fkl.tasklet.message.domain.query.MessageQueueQuery;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/14 21:31
 */
public interface MessageQueueRepository {
    void save(MessageQueue messageQueue);

    List<MessageQueue> removeByUniqueIdList(List<String> uniqueIdList);

    List<MessageQueue> selectList(MessageQueueQuery query);

    MessageQueue selectOne(MessageQueueQuery query);
}
