package com.fkl.tasklet.message.api.facade;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.domain.entity.MessageBind;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/30 17:17
 */
public interface MessageBindFacade {
    ResponseResult<List<MessageBind>> selectFixedList();

}
