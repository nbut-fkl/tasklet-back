package com.fkl.tasklet.message.application.service;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.dto.MessageExchangeDto;
import com.fkl.tasklet.message.api.request.ExchangeListRequest;
import com.fkl.tasklet.message.api.request.ExchangeSendMessageRequest;
import com.fkl.tasklet.message.domain.entity.MessageExchange;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/13 11:44
 */
public interface MessageExchangeService {
    ResponseResult list(ExchangeListRequest request, Boolean getDto);

    ResponseResult<MessageExchange> add(MessageExchangeDto request);

    ResponseResult delete(List<String> uniqueIdList);

    ResponseResult detail(String uniqueId, Boolean getDto);

    ResponseResult sendMessage(ExchangeSendMessageRequest request);
}
