package com.fkl.tasklet.common.config.cache.config;

import com.fkl.tasklet.auth.api.facade.AuthOrganizationFacade;
import com.fkl.tasklet.auth.domain.entity.AuthOrganization;
import com.fkl.tasklet.common.config.cache.CacheValueClient;
import com.fkl.tasklet.common.enums.CachePrefixEnum;
import com.fkl.tasklet.common.response.ResponseResult;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * @author fkl
 * @since 2025/11/30 1:31
 */
@Component
@Slf4j
public class ClearCacheScheduler {
    @Resource
    private AuthOrganizationFacade authOrganizationFacade;

    @Resource
    private CacheValueClient cacheValueClient;

    @Scheduled(cron = "0 5 0 * * ?")
    public void clearCache() {
        log.info("开始清除前一日的缓存数据");

        ResponseResult<List<AuthOrganization>> orgResult = authOrganizationFacade.selectAll();
        if (!orgResult.isSuccess()) {
            log.error("获取组织列表失败");
        }
        for (AuthOrganization org : orgResult.getData()) {
            cacheValueClient.evict(CachePrefixEnum.MESSAGE_SEND_TOTAL.getCode()
                    + org.getId() + "_" + LocalDate.now().minusDays(1).toString());
        }

        log.info("缓存清除完成");
    }
}
