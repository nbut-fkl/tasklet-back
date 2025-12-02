package com.fkl.tasklet.message.interfaces.facade;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.facade.MessageQueueFacade;
import com.fkl.tasklet.message.application.service.MessageQueueService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * @author fkl
 * @since 2025/11/30 1:45
 */
@Component
public class MessageQueueFacadeImpl implements MessageQueueFacade {
    @Resource
    private MessageQueueService messageQueueService;

    @Override
    public ResponseResult<Long> getOrgMessageInQueueTotal(Long orgId) {
        return messageQueueService.getOrgMessageInQueueTotal(orgId);
    }
}
