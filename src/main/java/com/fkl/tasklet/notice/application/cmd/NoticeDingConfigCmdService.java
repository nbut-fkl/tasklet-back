package com.fkl.tasklet.notice.application.cmd;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.notice.domain.entity.NoticeDingConfig;

/**
 * @author fkl
 * @since 2025/11/29 13:40
 */
public interface NoticeDingConfigCmdService {
    ResponseResult add(NoticeDingConfig request);

    ResponseResult update(NoticeDingConfig request);

    ResponseResult delete(Long id);
}
