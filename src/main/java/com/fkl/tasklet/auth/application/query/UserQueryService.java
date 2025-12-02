package com.fkl.tasklet.auth.application.query;

import com.fkl.tasklet.auth.api.dto.AuthUserDto;
import com.fkl.tasklet.auth.api.request.AuthUserPageRequest;
import com.fkl.tasklet.auth.api.request.UserLoginRequest;
import com.fkl.tasklet.auth.api.response.UserLoginResponse;
import com.fkl.tasklet.auth.domain.entity.AuthUser;
import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.common.response.ResponseResult;

import java.util.List;

public interface UserQueryService {

    List<AuthUser> selectByIds(List<Long> userIdList);

    ResponseResult<PageResponse<AuthUserDto>> pageUser(AuthUserPageRequest request);
}
