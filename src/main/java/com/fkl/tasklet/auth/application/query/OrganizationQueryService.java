package com.fkl.tasklet.auth.application.query;

import com.fkl.tasklet.auth.domain.entity.AuthOrganization;
import com.fkl.tasklet.common.response.ResponseResult;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/22 19:38
 */
public interface OrganizationQueryService {
    ResponseResult<List<AuthOrganization>>  selectAll();

    ResponseResult<AuthOrganization> selectById(Long id);
}
