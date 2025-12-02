package com.fkl.tasklet.message.domain.repository;

import com.fkl.tasklet.message.domain.entity.MessageBind;
import com.fkl.tasklet.message.domain.query.MessageBindQuery;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/13 14:23
 */
public interface MessageBindRepository {

    void removeByExchangeUniqueIdList(List<String> exchangeUniqueIdList);

    void removeByQueueUniqueIdList(List<String> queueUniqueIdList);

    List<MessageBind> selectList(MessageBindQuery query);

    MessageBind selectOne(MessageBindQuery query);

    void save(MessageBind messageBind);

    List<MessageBind> removeByUniqueIdList(List<String> uniqueIdList);
}
