package com.fkl.tasklet.notice.domain.repository;

import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.notice.domain.entity.NoticeDingConfig;
import com.fkl.tasklet.notice.domain.query.NoticeDingConfigQuery;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/29 13:39
 */
public interface NoticeDingConfigRepository {
    public NoticeDingConfig selectOne(NoticeDingConfigQuery query);

    public List<NoticeDingConfig> selectList(NoticeDingConfigQuery query);

    int add(NoticeDingConfig data);

    int update(NoticeDingConfig data);

    int deleteById(Long id);

    PageResponse<NoticeDingConfig> selectPage(NoticeDingConfigQuery query, Long pageNum, Long pageSize);

    List<NoticeDingConfig> selectByIdList(List<Long> idList);
}
