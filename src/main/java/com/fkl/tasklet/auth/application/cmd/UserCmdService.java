package com.fkl.tasklet.auth.application.cmd;

import com.fkl.tasklet.auth.api.dto.AuthUserDto;
import com.fkl.tasklet.auth.api.request.AuthUserUpdatePasswordRequest;
import com.fkl.tasklet.auth.api.request.UserLoginRequest;
import com.fkl.tasklet.auth.api.response.UserLoginResponse;
import com.fkl.tasklet.common.response.ResponseResult;

public interface UserCmdService {
    ResponseResult<UserLoginResponse> login(UserLoginRequest request);

    ResponseResult checkUser(String username, String password);

    ResponseResult createUser(AuthUserDto authUser);

    ResponseResult updateUser(AuthUserDto authUser);

    ResponseResult deleteUser(Long id);

    ResponseResult updatePassword(AuthUserUpdatePasswordRequest request);

    ResponseResult logout(Long id);
}
