package com.fkl.tasklet.message.api.interfaces;

import com.fkl.tasklet.common.response.ResponseResult;

/**
 * @author fkl
 * @since 2025/11/27 0:34
 */
public interface MessageListener {
    public ResponseResult handle(String message);

    public String getQueueUniqueId();

    void setQueueUniqueId(String data);
}
