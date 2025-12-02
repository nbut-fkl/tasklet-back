package com.fkl.tasklet.message.interfaces.facade;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.facade.MessageBindFacade;
import com.fkl.tasklet.message.application.service.MessageBindService;
import com.fkl.tasklet.message.domain.entity.MessageBind;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/30 17:17
 */
@Component
public class MessageBindFacadeImpl implements MessageBindFacade {
    @Resource
    private MessageBindService messageBindService;

    @Override
    public ResponseResult<List<MessageBind>> selectFixedList() {
        return messageBindService.selectFixedList();
    }
}
