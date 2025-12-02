package com.fkl.tasklet.message.application.service;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.interfaces.MessageListener;
import com.fkl.tasklet.message.api.request.MessageHandleRequest;

import java.util.List;
import java.util.Map;

/**
 * @author fkl
 * @since 2025/11/26 22:38
 */
public interface MessageHandleService {
    Map<String, List<MessageListener>> getListenerMap();

    ResponseResult messageHandle(String message, String exchangeUniqueId, String routingKey);

    ResponseResult registerListener(MessageListener listener);

    ResponseResult initOrgData(Long orgId, Long userId);
}
