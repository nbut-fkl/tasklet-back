package com.fkl.tasklet.message.application.service.impl.bind;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson2.JSON;
import com.fkl.tasklet.common.config.cache.CacheValueClient;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.enums.CachePrefixEnum;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.dto.MessageBindDto;
import com.fkl.tasklet.message.api.dto.MessageExchangeDto;
import com.fkl.tasklet.message.api.dto.MessageQueueDto;
import com.fkl.tasklet.message.api.request.BindDeleteRequest;
import com.fkl.tasklet.message.api.request.BindListRequest;
import com.fkl.tasklet.message.application.config.client.LocalMqClient;
import com.fkl.tasklet.message.application.service.MessageBindService;
import com.fkl.tasklet.message.application.utils.MessageBindFillUtil;
import com.fkl.tasklet.message.domain.entity.MessageBind;
import com.fkl.tasklet.message.domain.query.MessageBindQuery;
import com.fkl.tasklet.message.domain.repository.MessageBindRepository;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author fkl
 * @since 2025/11/16 14:22
 */
@Component
@ConditionalOnProperty(name = "tasklet.mq.type", havingValue = "local")
public class LocalBindServiceImpl implements MessageBindService {
    /*
     * exchange、queue_routingKey、MessageBind  //    queue、exchange_routingKey、MessageBind
     * */
    @Resource
    private CacheValueClient<String, Map<String, MessageBind>> cacheValueClient;
    @Resource
    private MessageBindRepository messageBindRepository;
    @Resource
    private LocalMqClient localMqClient;

    @Override
    public ResponseResult list(BindListRequest request, Boolean getDto) {
        Long orgId = Objects.nonNull(request.getOrgId()) ? request.getOrgId() : CurrentUser.getOrganizationId();

        Map<String, MessageBind> bindMap = new HashMap<>();
        if (StringUtils.isNotEmpty(request.getExchangeUniqueId())) {
            bindMap = cacheValueClient.get(CachePrefixEnum.LOCAL_MQ_ORG_EXCHANGE_BIND_LIST.getCode() +
                    request.getExchangeUniqueId() + "_" + orgId);
        } else if (StringUtils.isNotEmpty(request.getQueueUniqueId())) {
            bindMap = cacheValueClient.get(CachePrefixEnum.LOCAL_MQ_ORG_QUEUE_BIND_LIST.getCode() +
                    request.getQueueUniqueId() + "_" + orgId);
        }
        if (Objects.isNull(bindMap)) {
            bindMap = new HashMap<>();
        }

        List<MessageBind> bindList = new ArrayList<>(bindMap.values());
        if (Objects.nonNull(getDto) || getDto) {
            List<MessageBindDto> dataList = bindList.stream().map(messageBind -> {
                MessageBindFillUtil.doFill(messageBind);
                if (Objects.isNull(messageBind.getMessageExchange()) || Objects.isNull(messageBind.getMessageQueue())) {
                    return null;
                }

                MessageBindDto messageBindDto = BeanUtil.copyProperties(messageBind, MessageBindDto.class,
                        "messageExchange", "messageQueue");

                MessageExchangeDto exchangeDto = BeanUtil.copyProperties(messageBind.getMessageExchange(),
                        MessageExchangeDto.class, "arguments");
                exchangeDto.setArguments(JSON.parseObject(messageBind.getMessageExchange().getArguments(), Map.class));
                messageBindDto.setMessageExchange(exchangeDto);

                MessageQueueDto queueDto = BeanUtil.copyProperties(messageBind.getMessageQueue(),
                        MessageQueueDto.class, "arguments");
                queueDto.setArguments(JSON.parseObject(messageBind.getMessageQueue().getArguments(), Map.class));
                messageBindDto.setMessageQueue(queueDto);

                return messageBindDto;
            }).filter(Objects::nonNull).collect(Collectors.toList());
            return ResponseResult.success(dataList);
        } else {
            return ResponseResult.success(bindList);
        }
    }

    @Override
    public ResponseResult add(MessageBindDto request) {
        Long orgId = Objects.isNull(request.getOrgId()) ? CurrentUser.getOrganizationId() : request.getOrgId();
        LocalDateTime now = LocalDateTime.now();

        if (StringUtils.isEmpty(request.getExchangeUniqueId()) ||
                StringUtils.isEmpty(request.getQueueUniqueId())) {
            return ResponseResult.error("绑定的交换机和队列不能为空");
        }

        MessageBind messageBind = null;
        Map<String, MessageBind> bindMap = cacheValueClient.get(CachePrefixEnum.LOCAL_MQ_ORG_EXCHANGE_BIND_LIST.getCode() +
                request.getExchangeUniqueId() + "_" + orgId);
        if (Objects.isNull(bindMap)) {
            bindMap = new HashMap<>();
        }
        if (Objects.nonNull(bindMap.get(request.getQueueUniqueId() + "_" + request.getRoutingKey()))) {
            return ResponseResult.error("交换机和队列对应的routingKey【{}】已存在", request.getRoutingKey());
        }

        messageBind = BeanUtil.copyProperties(request, MessageBind.class);
        if (StringUtils.isEmpty(messageBind.getUniqueId())) {
            messageBind.setUniqueId(UUID.randomUUID().toString());
        }
        if (Objects.isNull(messageBind.getOrgId())) {
            messageBind.setOrgId(orgId);
        }
        if (Objects.isNull(messageBind.getUserId())) {
            messageBind.setUserId(CurrentUser.getUserId());
        }
        if (Objects.isNull(messageBind.getCreatedAt())) {
            messageBind.setCreatedAt(now);
        }
        if (Objects.isNull(messageBind.getUpdatedAt())) {
            messageBind.setUpdatedAt(now);
        }
        if (request.getPersistence()) {
            messageBind.setFixed(Objects.nonNull(request.getInit()) && request.getInit());
            messageBindRepository.save(messageBind);
        }

        // local綁定隊列
        Map<String, MessageBind> exchangeBindMap = cacheValueClient.get(CachePrefixEnum.LOCAL_MQ_ORG_EXCHANGE_BIND_LIST.getCode() +
                request.getExchangeUniqueId() + "_" + orgId);
        if (Objects.isNull(exchangeBindMap)) {
            exchangeBindMap = new HashMap<>();
        }
        exchangeBindMap.put(request.getQueueUniqueId() + "_" + request.getRoutingKey(), messageBind);
        cacheValueClient.put(CachePrefixEnum.LOCAL_MQ_ORG_EXCHANGE_BIND_LIST.getCode() +
                request.getExchangeUniqueId() + "_" + orgId, exchangeBindMap);

        Map<String, MessageBind> queueBindMap = cacheValueClient.get(CachePrefixEnum.LOCAL_MQ_ORG_QUEUE_BIND_LIST.getCode() +
                request.getQueueUniqueId() + "_" + orgId);
        if (Objects.isNull(queueBindMap)) {
            queueBindMap = new HashMap<>();
        }
        queueBindMap.put(request.getExchangeUniqueId() + "_" + request.getRoutingKey(), messageBind);
        cacheValueClient.put(CachePrefixEnum.LOCAL_MQ_ORG_QUEUE_BIND_LIST.getCode() +
                request.getQueueUniqueId() + "_" + orgId, queueBindMap);

        localMqClient.binding(request.getExchangeUniqueId(), LocalMqClient.Binding.builder()
                .queueUniqueId(messageBind.getQueueUniqueId())
                .routingKey(messageBind.getRoutingKey())
                .build());

        return ResponseResult.success(messageBind);
    }

    @Override
    public ResponseResult delete(BindDeleteRequest request) {
        Long orgId = CurrentUser.getOrganizationId();

        List<MessageBind> messageBindList = new ArrayList<>();
        List<String> keyList = request.getKeyList().stream().map(x -> {
            return x.getUniqueId() + "_" + x.getRoutingKey();
        }).collect(Collectors.toList());
        if ("exchange".equals(request.getType())) {
            ResponseResult<List<MessageBind>> result = list(BindListRequest.builder()
                    .exchangeUniqueId(request.getRootUniqueId())
                    .build(), false);
            if (!result.isSuccess()) {
                return ResponseResult.error("查询交换机绑定数据失败");
            }
            messageBindList = result.getData().stream().filter(x -> {
                return keyList.contains(x.getUniqueId() + "_" + x.getRoutingKey());
            }).collect(Collectors.toList());
        } else if ("queue".equals(request.getType())) {
            ResponseResult<List<MessageBind>> result = list(BindListRequest.builder()
                    .queueUniqueId(request.getRootUniqueId())
                    .build(), false);
            if (!result.isSuccess()) {
                return ResponseResult.error("查询交换机绑定数据失败");
            }
            messageBindList = result.getData().stream().filter(x -> {
                return keyList.contains(x.getUniqueId() + "_" + x.getRoutingKey());
            }).collect(Collectors.toList());
        }
        for (MessageBind messageBind : messageBindList) {
            if (Objects.nonNull(messageBind.getFixed()) && messageBind.getFixed()) {
                return ResponseResult.error("固定绑定无法解绑");
            }
        }

        List<String> uniqueIdList = messageBindList.stream().map(MessageBind::getUniqueId).collect(Collectors.toList());
        // 删除数据库绑定数据
        messageBindRepository.removeByUniqueIdList(uniqueIdList);
        // 删除local数据
        messageBindList.forEach(x -> {
            Map<String, MessageBind> exchangeBindMap = cacheValueClient.get(CachePrefixEnum.LOCAL_MQ_ORG_EXCHANGE_BIND_LIST.getCode()
                    + x.getExchangeUniqueId() + "_" + orgId);
            exchangeBindMap.remove(x.getQueueUniqueId() + "_" + x.getRoutingKey());
            cacheValueClient.put(CachePrefixEnum.LOCAL_MQ_ORG_EXCHANGE_BIND_LIST.getCode()
                    + x.getExchangeUniqueId() + "_" + orgId, exchangeBindMap);

            Map<String, MessageBind> queueBindMap = cacheValueClient.get(CachePrefixEnum.LOCAL_MQ_ORG_QUEUE_BIND_LIST.getCode()
                    + x.getQueueUniqueId() + "_" + orgId);
            queueBindMap.remove(x.getExchangeUniqueId() + "_" + x.getRoutingKey());
            cacheValueClient.put(CachePrefixEnum.LOCAL_MQ_ORG_QUEUE_BIND_LIST.getCode()
                    + x.getQueueUniqueId() + "_" + orgId, queueBindMap);
        });

        if ("exchange".equals(request.getType())) {
            localMqClient.unbind(request.getRootUniqueId(), request.getKeyList().stream().map(x -> {
                return LocalMqClient.Binding.builder()
                        .queueUniqueId(x.getUniqueId())
                        .routingKey(x.getRoutingKey())
                        .build();
            }).collect(Collectors.toList()));
        } else if ("queue".equals(request.getType())) {
            for (BindDeleteRequest.BindDeleteKey bindDeleteKey : request.getKeyList()) {
                localMqClient.unbind(bindDeleteKey.getUniqueId(), Arrays.asList(LocalMqClient.Binding.builder()
                        .routingKey(bindDeleteKey.getRoutingKey())
                        .queueUniqueId(request.getRootUniqueId())
                        .build()));
            }
        }
        return ResponseResult.success();
    }

    @Override
    public ResponseResult<List<MessageBind>> selectFixedList() {
        return ResponseResult.success(messageBindRepository.selectList(MessageBindQuery.builder()
                .fixed(true)
                .build()));
    }

    public void deleteAllByQueue(List<String> uniqueIdList) {
        Long orgId = CurrentUser.getOrganizationId();

        for (String queueUniqueId : uniqueIdList) {
            Map<String, MessageBind> queueBindMap = cacheValueClient.get(CachePrefixEnum.LOCAL_MQ_ORG_QUEUE_BIND_LIST.getCode()
                    + queueUniqueId + "_" + orgId);
            cacheValueClient.evict(CachePrefixEnum.LOCAL_MQ_ORG_QUEUE_BIND_LIST.getCode() + queueUniqueId + "_" + orgId);

            if (Objects.nonNull(queueBindMap)) {
                for (MessageBind bind : queueBindMap.values()) {
                    Map<String, MessageBind> exchangeBindMap = cacheValueClient.get(CachePrefixEnum.LOCAL_MQ_ORG_EXCHANGE_BIND_LIST.getCode()
                            + bind.getExchangeUniqueId() + "_" + orgId);
                    exchangeBindMap.remove(bind.getQueueUniqueId() + "_" + bind.getRoutingKey());
                    cacheValueClient.put(CachePrefixEnum.LOCAL_MQ_ORG_EXCHANGE_BIND_LIST.getCode()
                            + bind.getExchangeUniqueId() + "_" + orgId, exchangeBindMap);
                }
            }
        }
    }

    public void deleteAllByExchange(List<String> uniqueIdList) {
        Long orgId = CurrentUser.getOrganizationId();

        for (String exchangeUniqueId : uniqueIdList) {
            Map<String, MessageBind> exchangeBindMap = cacheValueClient.get(CachePrefixEnum.LOCAL_MQ_ORG_EXCHANGE_BIND_LIST.getCode()
                    + exchangeUniqueId + "_" + orgId);
            cacheValueClient.evict(CachePrefixEnum.LOCAL_MQ_ORG_EXCHANGE_BIND_LIST.getCode() + exchangeUniqueId + "_" + orgId);

            if (Objects.nonNull(exchangeBindMap)) {
                for (MessageBind bind : exchangeBindMap.values()) {
                    Map<String, MessageBind> queueBindMap = cacheValueClient.get(CachePrefixEnum.LOCAL_MQ_ORG_QUEUE_BIND_LIST.getCode()
                            + bind.getQueueUniqueId() + "_" + orgId);
                    queueBindMap.remove(bind.getExchangeUniqueId() + "_" + bind.getRoutingKey());
                    cacheValueClient.put(CachePrefixEnum.LOCAL_MQ_ORG_QUEUE_BIND_LIST.getCode()
                            + bind.getQueueUniqueId() + "_" + orgId, queueBindMap);
                }
            }
        }
    }
}
