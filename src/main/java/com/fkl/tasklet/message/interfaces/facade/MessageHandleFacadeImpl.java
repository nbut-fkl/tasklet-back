package com.fkl.tasklet.message.interfaces.facade;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.facade.MessageHandleFacade;
import com.fkl.tasklet.message.api.interfaces.MessageListener;
import com.fkl.tasklet.message.api.request.MessageHandleRequest;
import com.fkl.tasklet.message.application.service.MessageHandleService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * @author fkl
 * @since 2025/11/26 22:36
 */
@Component
public class MessageHandleFacadeImpl implements MessageHandleFacade {
    @Resource
    private MessageHandleService messageHandleService;

    @Override
    public ResponseResult messageHandle(String message, String exchangeUniqueId, String routingKey) {
        return messageHandleService.messageHandle(message, exchangeUniqueId, routingKey);
    }

    @Override
    public ResponseResult registerListener(MessageListener listener) {
        return messageHandleService.registerListener(listener);
    }

    @Override
    public ResponseResult initOrgData(Long orgId, Long userId) {
        return messageHandleService.initOrgData(orgId, userId);
    }
}
