package com.fkl.tasklet.message.application.config.client;

import com.fkl.tasklet.message.api.request.QueueListRequest;
import com.fkl.tasklet.message.api.request.QueueMessageListRequest;
import com.fkl.tasklet.message.api.response.QueueMessageListResponse;
import com.fkl.tasklet.message.domain.entity.MessageContent;
import com.fkl.tasklet.message.domain.entity.MqMessageEntity;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * @author fkl
 * @since 2025/11/12 11:34
 */

public interface MqClient {
    void sendMessage(String exchange, String routingKey, String message);

    void sendMessageDirectQueue(String queueUniqueId, String message);

    QueueMessageListResponse getMessageList(QueueMessageListRequest request);

    Map<String, String> getQueueList(Set<String> exchangeUniqueIdAndRoutingKeyList);

    void initMessage(String queueUniqueId, List<String> initList);

    Long getQueueMessageTotal(List<String> queueUniqueIdList);
}
