package com.fkl.tasklet.auth.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fkl.tasklet.auth.domain.entity.AuthOrganization;
import com.fkl.tasklet.auth.domain.repository.OrganizationRepository;
import com.fkl.tasklet.auth.infrastructure.mapper.OrganizationMapper;
import jakarta.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class OrganizationRepositoryImpl implements OrganizationRepository {
    @Resource
    private OrganizationMapper organizationMapper;

    @Override
    public AuthOrganization selectByCode(String code) {
        LambdaQueryWrapper<AuthOrganization> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AuthOrganization::getCode, code).last("LIMIT 1");
        return organizationMapper.selectOne(queryWrapper);
    }

    @Override
    public Long insertData(AuthOrganization organization) {
        LocalDateTime now = LocalDateTime.now();
        organization.setCreatedAt(now);
        organization.setUpdatedAt(now);

        int inserted = organizationMapper.insert(organization);
        return organization.getId();
    }

    @Override
    public List<AuthOrganization> selectByIds(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return new ArrayList<>();
        }
        return organizationMapper.selectBatchIds(ids);
    }

    @Override
    public AuthOrganization selectById(Long id) {
        return organizationMapper.selectById(id);
    }

    @Override
    public List<AuthOrganization> selectAll() {
        return organizationMapper.selectList(null);
    }
}
