package com.fkl.tasklet.notice.application.query.impl;

import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.notice.api.request.NoticeDingConfigPageRequest;
import com.fkl.tasklet.notice.application.query.NoticeDingConfigQueryService;
import com.fkl.tasklet.notice.domain.entity.NoticeDingConfig;
import com.fkl.tasklet.notice.domain.query.NoticeDingConfigQuery;
import com.fkl.tasklet.notice.domain.repository.NoticeDingConfigRepository;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/29 13:40
 */
@Service
public class NoticeDingConfigQueryServiceImpl implements NoticeDingConfigQueryService {
    @Resource
    private NoticeDingConfigRepository noticeDingConfigRepository;

    @Override
    public ResponseResult page(NoticeDingConfigPageRequest request) {
        PageResponse<NoticeDingConfig> pageResult = noticeDingConfigRepository.selectPage(NoticeDingConfigQuery.builder()
                .titleKey(request.getTitleKey())
                .secret(request.getSecret())
                .token(request.getToken())
                .build(), request.getPageNum(), request.getPageSize());

        return ResponseResult.success(pageResult);
    }

    @Override
    public ResponseResult list() {
        return ResponseResult.success(noticeDingConfigRepository.selectList(null));
    }

    @Override
    public ResponseResult<List<NoticeDingConfig>> selectByIdList(List<Long> idList) {
        return ResponseResult.success(noticeDingConfigRepository.selectByIdList(idList));
    }
}
