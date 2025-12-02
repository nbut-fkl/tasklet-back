package com.fkl.tasklet.message.application.service.impl.bind;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson2.JSON;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.enums.CachePrefixEnum;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.dto.MessageBindDto;
import com.fkl.tasklet.message.api.dto.MessageExchangeDto;
import com.fkl.tasklet.message.api.dto.MessageQueueDto;
import com.fkl.tasklet.message.api.request.BindDeleteRequest;
import com.fkl.tasklet.message.api.request.BindListRequest;
import com.fkl.tasklet.message.application.config.client.RedisMqClient;
import com.fkl.tasklet.message.application.service.MessageBindService;
import com.fkl.tasklet.message.application.utils.MessageBindFillUtil;
import com.fkl.tasklet.message.domain.entity.MessageBind;
import com.fkl.tasklet.message.domain.query.MessageBindQuery;
import com.fkl.tasklet.message.domain.repository.MessageBindRepository;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author fkl
 * @since 2025/11/16 14:22
 */
@Component
@ConditionalOnProperty(name = "tasklet.mq.type", havingValue = "redis")
public class RedisBindServiceImpl implements MessageBindService {

    /*
     * exchange,queue_routingKey,messageBind   //     queue、exchange_routingKey、messageBind
     * */
    @Resource
    private RedisTemplate<String, MessageBind> redisTemplate;

    @Resource
    private MessageBindRepository messageBindRepository;

    @Resource
    private RedisMqClient redisMqClient;

    @Override
    public ResponseResult list(BindListRequest request, Boolean getDto) {
        Long orgId = Objects.nonNull(request.getOrgId()) ? request.getOrgId() : CurrentUser.getOrganizationId();
        HashOperations<String, String, MessageBind> hashOperations = redisTemplate.opsForHash();

        Map<String, MessageBind> bindMap = new HashMap<>();
        if (StringUtils.isNotEmpty(request.getExchangeUniqueId())) {
            bindMap = hashOperations
                    .entries(CachePrefixEnum.REDIS_MQ_ORG_EXCHANGE_BIND_LIST.getCode() +
                            request.getExchangeUniqueId() + "_" + orgId);
        } else if (StringUtils.isNotEmpty(request.getQueueUniqueId())) {
            bindMap = hashOperations
                    .entries(CachePrefixEnum.REDIS_MQ_ORG_QUEUE_BIND_LIST.getCode() +
                            request.getQueueUniqueId() + "_" + orgId);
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
        HashOperations<String, String, MessageBind> hashOperations = redisTemplate.opsForHash();

        if (StringUtils.isEmpty(request.getExchangeUniqueId()) ||
                StringUtils.isEmpty(request.getQueueUniqueId())) {
            return ResponseResult.error("绑定的交换机和队列不能为空");
        }

        MessageBind messageBind = null;
        if (Objects.nonNull(hashOperations.get(CachePrefixEnum.REDIS_MQ_ORG_EXCHANGE_BIND_LIST.getCode() +
                        request.getExchangeUniqueId() + "_" + orgId,
                request.getQueueUniqueId() + "_" + request.getRoutingKey()))) {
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

        // redis队列绑定
        hashOperations.put(CachePrefixEnum.REDIS_MQ_ORG_EXCHANGE_BIND_LIST.getCode() +
                        request.getExchangeUniqueId() + "_" + orgId,
                request.getQueueUniqueId() + "_" + request.getRoutingKey(), messageBind);
        hashOperations.put(CachePrefixEnum.REDIS_MQ_ORG_QUEUE_BIND_LIST.getCode() +
                        request.getQueueUniqueId() + "_" + orgId,
                request.getExchangeUniqueId() + "_" + request.getRoutingKey(), messageBind);

        redisMqClient.binding(request.getExchangeUniqueId(), RedisMqClient.Binding.builder()
                .queueUniqueId(request.getQueueUniqueId())
                .routingKey(request.getRoutingKey())
                .build());

        return ResponseResult.success(messageBind);
    }

    @Override
    @Transactional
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
            if(Objects.nonNull(messageBind.getFixed()) && messageBind.getFixed()){
                return ResponseResult.error("固定绑定无法解绑");
            }
        }
        List<String> uniqueIdList = messageBindList.stream().map(MessageBind::getUniqueId).collect(Collectors.toList());
        // 删除数据库绑定数据
        messageBindRepository.removeByUniqueIdList(uniqueIdList);
        // 删除redis数据
        HashOperations<String, Object, Object> hashOperations = redisTemplate.opsForHash();
        messageBindList.forEach(x -> {
            hashOperations.delete(CachePrefixEnum.REDIS_MQ_ORG_EXCHANGE_BIND_LIST.getCode() +
                            x.getExchangeUniqueId() + "_" + orgId,
                    x.getQueueUniqueId() + "_" + x.getRoutingKey());
            hashOperations.delete(CachePrefixEnum.REDIS_MQ_ORG_QUEUE_BIND_LIST.getCode() +
                            x.getMessageQueue() + "_" + orgId,
                    x.getExchangeUniqueId() + "_" + x.getRoutingKey());
        });

        if ("exchange".equals(request.getType())) {
            redisMqClient.unbind(request.getRootUniqueId(), request.getKeyList().stream().map(x -> {
                return RedisMqClient.Binding.builder()
                        .queueUniqueId(x.getUniqueId())
                        .routingKey(x.getRoutingKey())
                        .build();
            }).collect(Collectors.toList()));
        } else if ("queue".equals(request.getType())) {
            for (BindDeleteRequest.BindDeleteKey bindDeleteKey : request.getKeyList()) {
                redisMqClient.unbind(bindDeleteKey.getUniqueId(), Arrays.asList(RedisMqClient.Binding.builder()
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
}
