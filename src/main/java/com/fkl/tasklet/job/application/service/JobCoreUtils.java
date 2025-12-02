package com.fkl.tasklet.job.application.service;

import com.fkl.tasklet.auth.api.facade.AuthUserFacade;
import com.fkl.tasklet.auth.domain.entity.AuthUser;
import com.fkl.tasklet.common.config.cache.CacheValueClient;
import com.fkl.tasklet.common.enums.CachePrefixEnum;
import com.fkl.tasklet.common.response.ResponseResult;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Component
public class JobCoreUtils {
    @Resource
    private CacheValueClient<String, AuthUser> cacheValueClient;

    @Resource
    private AuthUserFacade authUserFacade;

    /*
     * 校验用户
     * */
    public AuthUser checkUser(String username, String password, String executorUUID) {
        AuthUser user = cacheValueClient.get(CachePrefixEnum.JOB_REGISTER_AUTHORIZATION.getCode() + executorUUID);
        if (Objects.nonNull(user)) {
            return user;
        }
        ResponseResult<AuthUser> userCheckResult = authUserFacade.checkUser(username, password);
        if (!userCheckResult.isSuccess()) {
            return null;
        }
        user = userCheckResult.getData();
        cacheValueClient.put(CachePrefixEnum.JOB_REGISTER_AUTHORIZATION.getCode() + executorUUID, user, 1, TimeUnit.HOURS);
        return user;
    }
}
