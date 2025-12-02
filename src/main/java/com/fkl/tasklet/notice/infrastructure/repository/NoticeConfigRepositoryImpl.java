package com.fkl.tasklet.notice.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.notice.domain.entity.NoticeConfig;
import com.fkl.tasklet.notice.domain.query.NoticeConfigQuery;
import com.fkl.tasklet.notice.domain.repository.NoticeConfigRepository;
import com.fkl.tasklet.notice.infrastructure.mapper.NoticeConfigMapper;
import jakarta.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * @author fkl
 * @since 2025/11/11 21:31
 */
@Component
public class NoticeConfigRepositoryImpl implements NoticeConfigRepository {
    @Resource
    private NoticeConfigMapper noticeConfigMapper;

    @Override
    public List<NoticeConfig> selectList(NoticeConfigQuery query) {
        LambdaQueryWrapper<NoticeConfig> queryWrapper = buildQueryWrapper(query);
        return noticeConfigMapper.selectList(queryWrapper);
    }

    @Override
    public NoticeConfig selectOne(NoticeConfigQuery query) {
        LambdaQueryWrapper<NoticeConfig> queryWrapper = buildQueryWrapper(query);
        queryWrapper.last("LIMIT 1");
        return noticeConfigMapper.selectOne(queryWrapper);
    }

    @Override
    public PageResponse<NoticeConfig> selectPage(NoticeConfigQuery query, Long pageNumber, Long pageSize) {
        if (Objects.isNull(pageNumber) || Objects.isNull(pageSize)) {
            return PageResponse.buildEmpty();
        }
        LambdaQueryWrapper<NoticeConfig> queryWrapper = buildQueryWrapper(query);
        Page<NoticeConfig> page = new Page<>(pageNumber, pageSize);
        page = noticeConfigMapper.selectPage(page, queryWrapper);

        PageResponse<NoticeConfig> response = new PageResponse<>();
        response.setDataList(page.getRecords());
        response.setTotal(page.getTotal());
        response.setPageNum(pageNumber);

        return response;
    }

    @Override
    public int saveOrUpdate(NoticeConfig noticeConfig) {
        return noticeConfigMapper.insertOrUpdate(noticeConfig) ? 1 : 0;
    }

    @Override
    public NoticeConfig selectById(Long id) {
        return noticeConfigMapper.selectById(id);
    }

    private LambdaQueryWrapper<NoticeConfig> buildQueryWrapper(NoticeConfigQuery query) {
        LambdaQueryWrapper<NoticeConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(NoticeConfig::getOrgId, CurrentUser.getOrganizationId());
        queryWrapper.in(CollectionUtils.isNotEmpty(query.getIdList()), NoticeConfig::getId, query.getIdList());
        queryWrapper.like(StringUtils.isNotEmpty(query.getTitle()), NoticeConfig::getTitle, query.getTitle());
        queryWrapper.eq(Objects.nonNull(query.getUserId()), NoticeConfig::getUserId, query.getUserId());
        queryWrapper.le(Objects.nonNull(query.getCreatedAtStart()), NoticeConfig::getCreatedAt, query.getCreatedAtStart());
        queryWrapper.ge(Objects.nonNull(query.getCreatedAtEnd()), NoticeConfig::getCreatedAt, query.getCreatedAtEnd());
        queryWrapper.le(Objects.nonNull(query.getUpdatedAtStart()), NoticeConfig::getUpdatedAt, query.getUpdatedAtStart());
        queryWrapper.ge(Objects.nonNull(query.getUpdatedAtEnd()), NoticeConfig::getUpdatedAt, query.getUpdatedAtEnd());
        return queryWrapper;
    }
}
