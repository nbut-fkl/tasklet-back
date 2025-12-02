package com.fkl.tasklet.auth.api.facade;

import com.fkl.tasklet.auth.domain.entity.AuthOrganization;
import com.fkl.tasklet.common.response.ResponseResult;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/22 19:36
 */
public interface AuthOrganizationFacade {
    ResponseResult<List<AuthOrganization>> selectAll();

    ResponseResult<AuthOrganization> selectById(Long id);

}
