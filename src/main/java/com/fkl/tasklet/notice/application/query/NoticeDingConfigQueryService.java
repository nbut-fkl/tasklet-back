package com.fkl.tasklet.notice.application.query;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.notice.api.request.NoticeDingConfigPageRequest;
import com.fkl.tasklet.notice.domain.entity.NoticeDingConfig;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/29 13:40
 */
public interface NoticeDingConfigQueryService {
    ResponseResult page(NoticeDingConfigPageRequest request);

    ResponseResult list();

    ResponseResult<List<NoticeDingConfig>> selectByIdList(List<Long> idList);
}
