package com.fkl.tasklet.auth.api.facade;

import com.fkl.tasklet.auth.domain.entity.AuthUser;
import com.fkl.tasklet.common.response.ResponseResult;

import java.util.List;

public interface AuthUserFacade {
    ResponseResult<AuthUser> checkUser(String username, String password);

    List<AuthUser> selectByIds(List<Long> userIdList);
}
