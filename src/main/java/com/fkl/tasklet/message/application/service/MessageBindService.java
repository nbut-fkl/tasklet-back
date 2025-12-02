package com.fkl.tasklet.message.application.service;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.dto.MessageBindDto;
import com.fkl.tasklet.message.api.request.BindDeleteRequest;
import com.fkl.tasklet.message.api.request.BindListRequest;
import com.fkl.tasklet.message.domain.entity.MessageBind;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/13 11:44
 */
public interface MessageBindService {

    ResponseResult list(BindListRequest request,Boolean getDto);

    ResponseResult add(MessageBindDto request);

    ResponseResult delete(BindDeleteRequest request);

    ResponseResult<List<MessageBind>> selectFixedList();

}
