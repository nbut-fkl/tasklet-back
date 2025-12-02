package com.fkl.tasklet.message.api.facade;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.interfaces.MessageListener;

/**
 * @author fkl
 * @since 2025/11/26 22:36
 */
public interface MessageHandleFacade {
    ResponseResult messageHandle(String message, String exchangeUniqueId, String routingKey);

    ResponseResult registerListener(MessageListener listener);

    ResponseResult initOrgData(Long orgId,Long userId);
}
