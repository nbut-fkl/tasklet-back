package com.fkl.tasklet.message.api.facade;

import com.fkl.tasklet.common.response.ResponseResult;

/**
 * @author fkl
 * @since 2025/11/30 1:45
 */
public interface MessageQueueFacade {
    ResponseResult<Long> getOrgMessageInQueueTotal(Long orgId);
}
