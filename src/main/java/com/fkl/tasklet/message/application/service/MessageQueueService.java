package com.fkl.tasklet.message.application.service;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.dto.MessageExchangeDto;
import com.fkl.tasklet.message.api.dto.MessageQueueDto;
import com.fkl.tasklet.message.api.request.ExchangeListRequest;
import com.fkl.tasklet.message.api.request.QueueListRequest;
import com.fkl.tasklet.message.api.request.QueueMessageListRequest;
import com.fkl.tasklet.message.api.request.QueueSendMessageRequest;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/13 11:44
 */
public interface MessageQueueService {

    ResponseResult list(QueueListRequest request, Boolean getDto);

    ResponseResult add(MessageQueueDto request);

    ResponseResult delete(List<String> uniqueIdList);

    ResponseResult detail(String uniqueId, Boolean getDto);

    ResponseResult sendMessage(QueueSendMessageRequest request);

    ResponseResult messageList(QueueMessageListRequest request);

    ResponseResult<Long> getOrgMessageInQueueTotal(Long orgId);
}
