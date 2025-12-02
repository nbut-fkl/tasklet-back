package com.fkl.tasklet.auth.interfaces.facade;

import com.fkl.tasklet.auth.api.facade.AuthUserFacade;
import com.fkl.tasklet.auth.application.cmd.UserCmdService;
import com.fkl.tasklet.auth.application.query.UserQueryService;
import com.fkl.tasklet.auth.domain.entity.AuthUser;
import com.fkl.tasklet.common.response.ResponseResult;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AuthUserFacadeImpl implements AuthUserFacade {
    @Resource
    private UserCmdService userCmdService;

    @Resource
    private UserQueryService userQueryService;

    @Override
    public ResponseResult<AuthUser> checkUser(String username, String password) {
        return userCmdService.checkUser(username, password);
    }

    @Override
    public List<AuthUser> selectByIds(List<Long> userIdList) {
        return userQueryService.selectByIds(userIdList);
    }
}
