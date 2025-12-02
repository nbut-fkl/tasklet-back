package com.fkl.tasklet.auth.application.cmd.impl;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import com.fkl.tasklet.auth.api.dto.AuthUserDto;
import com.fkl.tasklet.auth.api.request.AuthUserUpdatePasswordRequest;
import com.fkl.tasklet.auth.api.request.UserLoginRequest;
import com.fkl.tasklet.auth.api.response.UserLoginResponse;
import com.fkl.tasklet.auth.application.cmd.UserCmdService;
import com.fkl.tasklet.auth.domain.entity.AuthOrganization;
import com.fkl.tasklet.auth.domain.entity.AuthUser;
import com.fkl.tasklet.auth.domain.query.AuthUserQuery;
import com.fkl.tasklet.auth.domain.repository.OrganizationRepository;
import com.fkl.tasklet.auth.domain.repository.UserRepository;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.common.utils.MD5Utils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;

@Service
@Slf4j
public class UserCmdServiceImpl implements UserCmdService {
    @Resource
    private UserRepository userRepository;
    @Resource
    private OrganizationRepository organizationRepository;

    @Override
    public ResponseResult login(UserLoginRequest request) {
        // 根据用户名查询user
        AuthUser user = userRepository.selectByUsername(request.getUsername());
        if (Objects.isNull(user)) {
            return ResponseResult.error("用户不存在");
        }
        if (!MD5Utils.verifyPassword(request.getPassword(), request.getPassword(), user.getPasswordHash())) {
            return ResponseResult.error("密码错误");
        }

        AuthOrganization organization = organizationRepository.selectById(user.getOrgId());

        StpUtil.login(user.getId());
        SaSession session = StpUtil.getSession();
        session.set(CurrentUser.ORG_ID, user.getOrgId());
        session.set(CurrentUser.USERNAME, user.getUsername());
        session.set(CurrentUser.ROLE, user.getRole());
        session.set(CurrentUser.ORG_CODE, Objects.nonNull(organization) ? organization.getCode() : null);

        return ResponseResult.success(UserLoginResponse.builder()
                .userId(user.getId())
                .realName(user.getRealName())
                .build());
    }

    @Override
    public ResponseResult checkUser(String username, String password) {
        AuthUser user = userRepository.selectByUsername(username);
        if (Objects.isNull(user)) {
            return ResponseResult.error("用户不存在");
        }
        if (!MD5Utils.verifyPassword(password, password, user.getPasswordHash())) {
            return ResponseResult.error("密码错误");
        }
        return ResponseResult.success(user);
    }

    @Override
    public ResponseResult createUser(AuthUserDto authUser) {
        LocalDateTime now = LocalDateTime.now();

        AuthUser user = new AuthUser();
        user.setUsername(CurrentUser.getOrganizationCode() + "_" + authUser.getUsername());
        user.setEmail(authUser.getEmail());
        user.setPhone(authUser.getPhone());
        user.setRealName(authUser.getRealName());
        user.setPasswordHash(MD5Utils.encryptWithSalt(authUser.getPassword(), authUser.getPassword()));
        user.setRole(authUser.getRole());
        user.setOrgId(CurrentUser.getOrganizationId());
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        Long id = userRepository.insertData(user);
        return ResponseResult.success(id);
    }

    @Override
    public ResponseResult updateUser(AuthUserDto authUserDto) {
        AuthUser user = userRepository.selectOne(AuthUserQuery.builder()
                .id(authUserDto.getId())
                .build());
        if (Objects.nonNull(authUserDto.getEmail())) {
            user.setEmail(authUserDto.getEmail());
        }
        if (Objects.nonNull(authUserDto.getPhone())) {
            user.setPhone(authUserDto.getPhone());
        }
        if (Objects.nonNull(authUserDto.getRealName())) {
            user.setRealName(authUserDto.getRealName());
        }
        if (Objects.nonNull(authUserDto.getRole())) {
            user.setRole(authUserDto.getRole());
        }
        user.setUpdatedAt(LocalDateTime.now());
        int ret = userRepository.updateData(user);
        return ret > 0 ? ResponseResult.success() : ResponseResult.error("更新失败");
    }

    @Override
    public ResponseResult deleteUser(Long id) {
        int ret = userRepository.deleteData(id);
        return ret > 0 ? ResponseResult.success() : ResponseResult.error("删除失败");
    }

    @Override
    public ResponseResult updatePassword(AuthUserUpdatePasswordRequest request) {
        AuthUser user = userRepository.selectOne(AuthUserQuery.builder()
                .id(request.getId())
                .build());
        if (Objects.isNull(user)) {
            return ResponseResult.error("用户不存在");
        }
        if (!MD5Utils.verifyPassword(request.getOldPassword(), request.getOldPassword(), user.getPasswordHash())) {
            return ResponseResult.error("旧密码错误");
        }
        if (request.getNewPassword().equals(request.getOldPassword())) {
            return ResponseResult.error("新密码不能与旧密码相同");
        }
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            return ResponseResult.error("新密码与确认密码不一致");
        }

        user.setPasswordHash(MD5Utils.encryptWithSalt(request.getNewPassword(), request.getNewPassword()));
        int ret = userRepository.updateData(user);
        return ret > 0 ? ResponseResult.success() : ResponseResult.error("更新失败");
    }

    @Override
    public ResponseResult logout(Long id) {
        StpUtil.logout(id);
        return ResponseResult.success();
    }
}
