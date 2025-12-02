package com.fkl.tasklet.notice.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.notice.domain.entity.NoticeDingConfig;
import com.fkl.tasklet.notice.domain.query.NoticeDingConfigQuery;
import com.fkl.tasklet.notice.domain.repository.NoticeDingConfigRepository;
import com.fkl.tasklet.notice.infrastructure.mapper.NoticeDingConfigMapper;
import jakarta.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author fkl
 * @since 2025/11/29 13:39
 */
@Component
public class NoticeDingConfigRepositoryImpl implements NoticeDingConfigRepository {
    @Resource
    private NoticeDingConfigMapper noticeDingConfigMapper;

    @Override
    public NoticeDingConfig selectOne(NoticeDingConfigQuery query) {
        LambdaQueryWrapper<NoticeDingConfig> queryWrapper = buildWrapper(query);
        queryWrapper.last("LIMIT 1");
        return noticeDingConfigMapper.selectOne(queryWrapper);
    }

    @Override
    public List<NoticeDingConfig> selectList(NoticeDingConfigQuery query) {
        LambdaQueryWrapper<NoticeDingConfig> queryWrapper = buildWrapper(query);
        return noticeDingConfigMapper.selectList(queryWrapper);
    }

    @Override
    public int add(NoticeDingConfig data) {
        return noticeDingConfigMapper.insert(data);
    }

    @Override
    public int update(NoticeDingConfig data) {
        return noticeDingConfigMapper.updateById(data);
    }

    @Override
    public int deleteById(Long id) {
        NoticeDingConfig noticeDingConfig = selectOne(NoticeDingConfigQuery.builder().id(id).build());
        if (Objects.isNull(noticeDingConfig)) {
            return 0;
        }
        return noticeDingConfigMapper.deleteById(noticeDingConfig);
    }

    @Override
    public PageResponse<NoticeDingConfig> selectPage(NoticeDingConfigQuery query, Long pageNum, Long pageSize) {
        LambdaQueryWrapper<NoticeDingConfig> queryWrapper = buildWrapper(query);
        IPage<NoticeDingConfig> page = new Page<>(pageNum, pageSize);
        page = noticeDingConfigMapper.selectPage(page, queryWrapper);

        PageResponse<NoticeDingConfig> result = new PageResponse<>();
        result.setDataList(page.getRecords());
        result.setTotal(page.getTotal());
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        return result;
    }

    @Override
    public List<NoticeDingConfig> selectByIdList(List<Long> idList) {
        if (CollectionUtils.isEmpty(idList)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<NoticeDingConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(NoticeDingConfig::getId, idList);
        queryWrapper.eq(NoticeDingConfig::getDeleted, false);
        return noticeDingConfigMapper.selectList(queryWrapper);
    }

    private LambdaQueryWrapper<NoticeDingConfig> buildWrapper(NoticeDingConfigQuery query) {
        LambdaQueryWrapper<NoticeDingConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(NoticeDingConfig::getOrgId, CurrentUser.getOrganizationId());
        queryWrapper.eq(NoticeDingConfig::getDeleted, false);
        if (Objects.nonNull(query)) {
            if (Objects.nonNull(query.getIdList()) && CollectionUtils.isEmpty(query.getIdList())) {
                queryWrapper.eq(NoticeDingConfig::getId, -1);
                return queryWrapper;
            }
            queryWrapper.eq(Objects.nonNull(query.getId()), NoticeDingConfig::getId, query.getId());
            queryWrapper.in(CollectionUtils.isNotEmpty(query.getIdList()), NoticeDingConfig::getId, query.getIdList());
            queryWrapper.eq(StringUtils.isNotEmpty(query.getTitle()), NoticeDingConfig::getTitle, query.getTitle());
            queryWrapper.like(StringUtils.isNotEmpty(query.getTitleKey()), NoticeDingConfig::getRemark, query.getTitleKey());
            queryWrapper.eq(StringUtils.isNotEmpty(query.getSecret()), NoticeDingConfig::getTitle, query.getSecret());
            queryWrapper.eq(StringUtils.isNotEmpty(query.getToken()), NoticeDingConfig::getTitle, query.getToken());
        }

        return queryWrapper;
    }
}
