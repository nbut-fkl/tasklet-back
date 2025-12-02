package com.fkl.tasklet.auth.interfaces.controller;

import com.fkl.tasklet.auth.api.dto.AuthUserDto;
import com.fkl.tasklet.auth.api.request.AuthUserPageRequest;
import com.fkl.tasklet.auth.api.request.AuthUserUpdatePasswordRequest;
import com.fkl.tasklet.auth.api.request.UserLoginRequest;
import com.fkl.tasklet.auth.api.response.UserLoginResponse;
import com.fkl.tasklet.auth.application.cmd.UserCmdService;
import com.fkl.tasklet.auth.application.query.UserQueryService;
import com.fkl.tasklet.auth.domain.entity.AuthUser;
import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.common.response.ResponseResult;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth/user")
public class UserController {
    @Resource
    private UserCmdService userCmdService;

    @Resource
    private UserQueryService userQueryService;

    @PostMapping("/login")
    @Operation(summary = "登录")
    public ResponseResult<UserLoginResponse> login(@RequestBody UserLoginRequest request) {
        return userCmdService.login(request);
    }

    @PostMapping("/updatePassword")
    @Operation(summary = "修改密码")
    public ResponseResult updatePassword(@RequestBody AuthUserUpdatePasswordRequest request) {
        return userCmdService.updatePassword(request);
    }


    @PostMapping("/page")
    @Operation(summary = "分页查询用户")
    public ResponseResult<PageResponse<AuthUserDto>> pageUser(@RequestBody AuthUserPageRequest request) {
        return userQueryService.pageUser(request);
    }

    @PostMapping("/create")
    @Operation(summary = "创建用户")
    public ResponseResult createUser(@RequestBody AuthUserDto authUser) {
        return userCmdService.createUser(authUser);
    }

    @PostMapping("/update")
    @Operation(summary = "更新用户")
    public ResponseResult updateUser(@RequestBody AuthUserDto authUser) {
        return userCmdService.updateUser(authUser);
    }

    @PostMapping("/delete/{id}")
    @Operation(summary = "删除用户")
    public ResponseResult deleteUser(@PathVariable Long id) {
        return userCmdService.deleteUser(id);
    }

    @PostMapping("/logout/{id}")
    @Operation(summary = "退出登录")
    public ResponseResult logout(@PathVariable("id") Long id) {
        return userCmdService.logout(id);
    }
}
