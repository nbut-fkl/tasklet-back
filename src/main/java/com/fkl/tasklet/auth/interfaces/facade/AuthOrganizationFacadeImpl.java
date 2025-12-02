package com.fkl.tasklet.auth.interfaces.facade;

import com.fkl.tasklet.auth.api.facade.AuthOrganizationFacade;
import com.fkl.tasklet.auth.application.query.OrganizationQueryService;
import com.fkl.tasklet.auth.domain.entity.AuthOrganization;
import com.fkl.tasklet.common.response.ResponseResult;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/22 19:36
 */
@Component
public class AuthOrganizationFacadeImpl implements AuthOrganizationFacade {
    @Resource
    private OrganizationQueryService organizationQueryService;

    @Override
    public ResponseResult<List<AuthOrganization>>  selectAll() {
        return organizationQueryService.selectAll();
    }

    @Override
    public ResponseResult<AuthOrganization> selectById(Long id) {
        return organizationQueryService.selectById(id);
    }
}
