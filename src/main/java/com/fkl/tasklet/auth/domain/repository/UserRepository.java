package com.fkl.tasklet.auth.domain.repository;

import com.fkl.tasklet.auth.domain.entity.AuthUser;
import com.fkl.tasklet.auth.domain.query.AuthUserQuery;
import com.fkl.tasklet.common.entity.PageResponse;

import java.util.List;

public interface UserRepository {
    Long insertData(AuthUser user);

    AuthUser selectByUsername(String username);

    List<AuthUser> selectList(AuthUserQuery query);

    PageResponse<AuthUser> selectPage(AuthUserQuery query, Long pageNum, Long pageSize);

    AuthUser selectOne(AuthUserQuery query);

    int updateData(AuthUser user);

    int deleteData(Long id);
}
