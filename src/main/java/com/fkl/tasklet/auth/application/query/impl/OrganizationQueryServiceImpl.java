package com.fkl.tasklet.auth.application.query.impl;

import com.fkl.tasklet.auth.application.query.OrganizationQueryService;
import com.fkl.tasklet.auth.domain.entity.AuthOrganization;
import com.fkl.tasklet.auth.domain.repository.OrganizationRepository;
import com.fkl.tasklet.common.response.ResponseResult;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/22 19:38
 */
@Service
public class OrganizationQueryServiceImpl implements OrganizationQueryService {
    @Resource
    private OrganizationRepository organizationRepository;

    @Override
    public ResponseResult<List<AuthOrganization>> selectAll() {
        return ResponseResult.success(organizationRepository.selectAll());
    }

    @Override
    public ResponseResult<AuthOrganization> selectById(Long id) {
        return ResponseResult.success(organizationRepository.selectById(id));
    }
}
