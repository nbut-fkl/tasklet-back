package com.fkl.tasklet.notice.interfaces.message.config;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.facade.MessageBindFacade;
import com.fkl.tasklet.message.api.facade.MessageHandleFacade;
import com.fkl.tasklet.message.api.interfaces.MessageListener;
import com.fkl.tasklet.message.domain.entity.MessageBind;
import com.fkl.tasklet.notice.api.message.MessageRegisterConfigInterface;
import com.fkl.tasklet.notice.interfaces.message.handle.JobNoticeMessageListener;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/27 0:52
 */
@Component
public class MessageRegisterConfig implements MessageRegisterConfigInterface {
    @Resource
    @Lazy
    private MessageHandleFacade messageHandleFacade;

    @Resource
    private JobNoticeMessageListener jobNoticeMessageListener;

    @Resource
    private MessageBindFacade messageBindFacade;

    /*
     * 向mq注册监听器
     * */
    @PostConstruct
    public void register() {
        ResponseResult<List<MessageBind>> result = messageBindFacade.selectFixedList();
        if (!result.isSuccess()) {
            throw new RuntimeException("初始化消息监听器失败");
        }
        List<MessageBind> bindList = result.getData();
        if (CollectionUtils.isNotEmpty(bindList)) {
            for (MessageBind bind : bindList) {
                registerListener(bind, jobNoticeMessageListener);
            }
        }
    }

    @Override
    public void registerListener(MessageBind bind, MessageListener listener) {
        listener.setQueueUniqueId(bind.getQueueUniqueId());
        messageHandleFacade.registerListener(listener);
    }
}
