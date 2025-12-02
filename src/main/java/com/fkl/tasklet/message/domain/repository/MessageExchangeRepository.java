package com.fkl.tasklet.message.domain.repository;

import com.fkl.tasklet.message.domain.entity.MessageExchange;
import com.fkl.tasklet.message.domain.entity.MessageQueue;
import com.fkl.tasklet.message.domain.query.MessageExchangeQuery;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/13 14:23
 */
public interface MessageExchangeRepository {
    int save(MessageExchange messageExchange);

   void removeByUniqueIdList(List<String> uniqueIdList);

    List<MessageExchange> selectList(MessageExchangeQuery query);

    MessageExchange selectOne(MessageExchangeQuery query);
}
