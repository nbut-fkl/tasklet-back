package com.fkl.tasklet.auth.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fkl.tasklet.auth.domain.entity.AuthUser;
import com.fkl.tasklet.auth.domain.query.AuthUserQuery;
import com.fkl.tasklet.auth.domain.repository.UserRepository;
import com.fkl.tasklet.auth.infrastructure.mapper.UserMapper;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.entity.PageResponse;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Component
public class UserRepositoryImpl implements UserRepository {
    @Resource
    private UserMapper userMapper;

    @Override
    public Long insertData(AuthUser user) {
        LocalDateTime now = LocalDateTime.now();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        int inserted = userMapper.insert(user);
        return user.getId();
    }

    @Override
    public AuthUser selectByUsername(String username) {
        LambdaQueryWrapper<AuthUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AuthUser::getUsername, username).eq(AuthUser::getDeleted, false).last("limit 1");
        return userMapper.selectOne(queryWrapper);
    }

    @Override
    public List<AuthUser> selectList(AuthUserQuery query) {
        LambdaQueryWrapper<AuthUser> queryWrapper = buildLambdaQueryWrapper(query);
        return userMapper.selectList(queryWrapper);
    }

    @Override
    public PageResponse<AuthUser> selectPage(AuthUserQuery query, Long pageNum, Long pageSize) {
        LambdaQueryWrapper<AuthUser> queryWrapper = buildLambdaQueryWrapper(query);
        IPage<AuthUser> page = new Page<>(pageNum, pageSize);
        page = userMapper.selectPage(page, queryWrapper);

        PageResponse<AuthUser> result = new PageResponse<>();
        result.setDataList(page.getRecords());
        result.setTotal(page.getTotal());
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        return result;
    }

    @Override
    public AuthUser selectOne(AuthUserQuery query) {
        LambdaQueryWrapper<AuthUser> queryWrapper = buildLambdaQueryWrapper(query);
        queryWrapper.last("LIMIT 1");
        return userMapper.selectOne(queryWrapper);
    }

    @Override
    public int updateData(AuthUser user) {
        return userMapper.updateById(user);
    }

    @Override
    public int deleteData(Long id) {
        LambdaUpdateWrapper<AuthUser> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(AuthUser::getId, id)
                .set(AuthUser::getDeleted, true);
        return userMapper.update(null, updateWrapper);
    }

    public LambdaQueryWrapper<AuthUser> buildLambdaQueryWrapper(AuthUserQuery query) {
        LambdaQueryWrapper<AuthUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AuthUser::getOrgId, CurrentUser.getOrganizationId());
        queryWrapper.eq(AuthUser::getDeleted, false);

        if (Objects.nonNull(query.getIdList()) && CollectionUtils.isEmpty(query.getIdList())) {
            queryWrapper.eq(AuthUser::getId, -1);
            return queryWrapper;
        }

        if (Objects.nonNull(query)) {
            queryWrapper.eq(Objects.nonNull(query.getId()), AuthUser::getId, query.getId());
            queryWrapper.in(CollectionUtils.isNotEmpty(query.getIdList()), AuthUser::getId, query.getIdList());
            queryWrapper.eq(StringUtils.isNotEmpty(query.getRealName()), AuthUser::getRealName, query.getRealName());
            queryWrapper.eq(StringUtils.isNotEmpty(query.getRole()), AuthUser::getUsername, query.getRole());
            queryWrapper.eq(StringUtils.isNotEmpty(query.getEmail()), AuthUser::getRole, query.getEmail());
            queryWrapper.eq(StringUtils.isNotEmpty(query.getPhone()), AuthUser::getPhone, query.getPhone());

        }
        return queryWrapper;
    }
}
