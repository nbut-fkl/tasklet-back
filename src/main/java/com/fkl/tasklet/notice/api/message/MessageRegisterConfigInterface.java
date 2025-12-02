package com.fkl.tasklet.notice.api.message;

import com.fkl.tasklet.message.api.interfaces.MessageListener;
import com.fkl.tasklet.message.domain.entity.MessageBind;

/**
 * @author fkl
 * @since 2025/12/1 0:28
 */
public interface MessageRegisterConfigInterface {
    void registerListener(MessageBind bind, MessageListener listener);
}
