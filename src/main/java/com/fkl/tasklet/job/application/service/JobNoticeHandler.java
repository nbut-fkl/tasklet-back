package com.fkl.tasklet.job.application.service;

import com.alibaba.fastjson2.JSON;
import com.fkl.tasklet.common.config.cache.CacheValueClient;
import com.fkl.tasklet.common.enums.CachePrefixEnum;
import com.fkl.tasklet.common.enums.NoticeConfigBehaviorEnum;
import com.fkl.tasklet.common.enums.NoticeConfigTypeEnum;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.JobNoticeRequest;
import com.fkl.tasklet.message.api.facade.MessageHandleFacade;
import com.fkl.tasklet.message.api.request.MessageHandleRequest;
import com.fkl.tasklet.message.domain.entity.MessageBind;
import jakarta.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @author fkl
 * @since 2025/11/26 21:25
 */
@Service
public class JobNoticeHandler {
    @Resource
    private MessageHandleFacade messageHandleFacade;

    @Resource
    private CacheValueClient<String, Map<String, List<MessageBind>>> cacheValueClient;

    public ResponseResult jobNotice(JobNoticeRequest request) {
        Map<String, List<MessageBind>> orgFixedBindMap = cacheValueClient.get(CachePrefixEnum.MESSAGE_FIXED_BIND.getCode());
        List<MessageBind> fixedBindList = orgFixedBindMap.get(String.valueOf(request.getOrgId()));
        if (CollectionUtils.isEmpty(fixedBindList)) {
            return ResponseResult.error("组织id：【" + request.getOrgId() + "】，未初始化固定通知消费队列");
        }
        MessageBind messageBind = fixedBindList.get(0);

        return messageHandleFacade.messageHandle(JSON.toJSONString(MessageHandleRequest.builder()
                .appName(request.getAppName())
                .appAddress(request.getAppAddress())
                .executorUuid(request.getExecutorUuid())
                .jobId(request.getJobId())
                .uniqueId(request.getUniqueId())
                .behaviorName(NoticeConfigBehaviorEnum.getDescByCode(request.getBehavior()))
                .typeName(NoticeConfigTypeEnum.getDescByCode(request.getType()))
                .title(request.getTitle())
                .content(request.getContent())
                .noticeTime(request.getCreateTime())
                .build()), messageBind.getExchangeUniqueId(), messageBind.getRoutingKey());
    }
}
