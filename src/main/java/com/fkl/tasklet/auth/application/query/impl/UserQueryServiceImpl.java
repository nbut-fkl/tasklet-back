package com.fkl.tasklet.auth.application.query.impl;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.fkl.tasklet.auth.api.dto.AuthUserDto;
import com.fkl.tasklet.auth.api.request.AuthUserPageRequest;
import com.fkl.tasklet.auth.api.request.UserLoginRequest;
import com.fkl.tasklet.auth.api.response.UserLoginResponse;
import com.fkl.tasklet.auth.application.cmd.UserCmdService;
import com.fkl.tasklet.auth.application.query.UserQueryService;
import com.fkl.tasklet.auth.domain.entity.AuthUser;
import com.fkl.tasklet.auth.domain.query.AuthUserQuery;
import com.fkl.tasklet.auth.domain.repository.OrganizationRepository;
import com.fkl.tasklet.auth.domain.repository.UserRepository;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.common.utils.MD5Utils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserQueryServiceImpl implements UserQueryService {
    @Resource
    private UserRepository userRepository;

    @Override
    public List<AuthUser> selectByIds(List<Long> userIdList) {
        if (CollectionUtils.isEmpty(userIdList)) {
            return new ArrayList<>();
        }
        AuthUserQuery query = new AuthUserQuery();
        query.setIdList(userIdList);
        return userRepository.selectList(query);
    }

    @Override
    public ResponseResult<PageResponse<AuthUserDto>> pageUser(AuthUserPageRequest request) {
        AuthUserQuery query = AuthUserQuery.builder()
                .idList(Objects.nonNull(request.getId()) ? Arrays.asList(request.getId()) : null)
                .email(request.getEmail())
                .phone(request.getPhone())
                .role(request.getRole())
                .realName(request.getRealName())
                .build();
        PageResponse<AuthUser> result = userRepository.selectPage(query, request.getPageNum(), request.getPageSize());
        List<AuthUserDto> dataList = result.getDataList().stream().map(authUser -> {
            AuthUserDto dto = new AuthUserDto();
            dto.setId(authUser.getId());
            dto.setUsername(authUser.getUsername());
            dto.setEmail(authUser.getEmail());
            dto.setPhone(authUser.getPhone());
            dto.setRealName(authUser.getRealName());
            dto.setRole(authUser.getRole());
            dto.setCreatedAt(authUser.getCreatedAt());
            dto.setUpdatedAt(authUser.getUpdatedAt());

            return dto;
        }).collect(Collectors.toList());

        PageResponse<AuthUserDto> response = new PageResponse<>();
        response.setDataList(dataList);
        response.setTotal(result.getTotal());
        response.setPageNum(result.getPageNum());
        response.setPageSize(result.getPageSize());
        return ResponseResult.success(response);
    }
}
