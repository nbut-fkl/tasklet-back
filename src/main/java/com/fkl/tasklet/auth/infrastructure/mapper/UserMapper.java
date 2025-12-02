package com.fkl.tasklet.auth.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fkl.tasklet.auth.domain.entity.AuthOrganization;
import com.fkl.tasklet.auth.domain.entity.AuthUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<AuthUser> {
}
