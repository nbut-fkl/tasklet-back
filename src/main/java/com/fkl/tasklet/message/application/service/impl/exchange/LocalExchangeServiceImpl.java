package com.fkl.tasklet.message.application.service.impl.exchange;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson2.JSON;
import com.fkl.tasklet.common.config.cache.CacheValueClient;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.enums.CachePrefixEnum;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.dto.MessageExchangeDto;
import com.fkl.tasklet.message.api.request.ExchangeListRequest;
import com.fkl.tasklet.message.api.request.ExchangeSendMessageRequest;
import com.fkl.tasklet.message.application.config.client.LocalMqClient;
import com.fkl.tasklet.message.application.service.MessageExchangeService;
import com.fkl.tasklet.message.application.service.impl.bind.LocalBindServiceImpl;
import com.fkl.tasklet.message.domain.entity.MessageExchange;
import com.fkl.tasklet.message.domain.query.MessageExchangeQuery;
import com.fkl.tasklet.message.domain.repository.MessageBindRepository;
import com.fkl.tasklet.message.domain.repository.MessageExchangeRepository;
import jakarta.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author fkl
 * @since 2025/11/13 14:05
 */
@Service
@ConditionalOnProperty(name = "tasklet.mq.type", havingValue = "local")
public class LocalExchangeServiceImpl implements MessageExchangeService {
    @Resource
    private CacheValueClient<String, Map<String, MessageExchange>> cacheValueClient;
    @Resource
    private CacheValueClient<String, Long> longCacheValueClient;
    @Resource
    private MessageExchangeRepository messageExchangeRepository;
    @Resource
    private MessageBindRepository messageBindRepository;
    @Resource
    private LocalMqClient localMqClient;
    @Resource
    private LocalBindServiceImpl localBindService;

    @Override
    public ResponseResult list(ExchangeListRequest request, Boolean getDto) {
        Long orgId = Objects.nonNull(request.getOrgId()) ? request.getOrgId() : CurrentUser.getOrganizationId();

        Map<String, MessageExchange> exchangeMap = cacheValueClient
                .get(CachePrefixEnum.LOCAL_MQ_EXCHANGE_LIST.getCode() + orgId);
        if (Objects.isNull(exchangeMap)) {
            return ResponseResult.success(new ArrayList<>());
        }
        if (Objects.isNull(getDto) || getDto) {
            List<MessageExchangeDto> dataList = exchangeMap.values().stream().map(x -> {
                MessageExchangeDto dto = BeanUtil.copyProperties(x, MessageExchangeDto.class, "arguments");
                dto.setArguments(JSON.parseObject(x.getArguments(), Map.class));
                return dto;
            }).filter(x -> {
                Boolean flag = true;
                if (StringUtils.isNotEmpty(request.getName())) {
                    if (!x.getName().contains(request.getName())) {
                        flag = false;
                    }
                }
                if (CollectionUtils.isNotEmpty(request.getUniqueIdList())) {
                    if (!request.getUniqueIdList().contains(x.getUniqueId())) {
                        flag = false;
                    }
                }
                return flag;
            }).collect(Collectors.toList());
            return ResponseResult.success(dataList);
        } else {
            List<MessageExchange> dataList = exchangeMap.values().stream().filter(x -> {
                if (StringUtils.isNotEmpty(request.getName())) {
                    if (!x.getName().contains(request.getName())) {
                        return false;
                    }
                }
                if (CollectionUtils.isNotEmpty(request.getUniqueIdList())) {
                    if (!request.getUniqueIdList().contains(x.getUniqueId())) {
                        return false;
                    }
                }
                return true;
            }).collect(Collectors.toList());
            return ResponseResult.success(dataList);
        }
    }

    @Override
    @Transactional
    public ResponseResult add(MessageExchangeDto request) {
        Long orgId = Objects.nonNull(request.getOrgId()) ? request.getOrgId() : CurrentUser.getOrganizationId();
        if (StringUtils.isNotEmpty(request.getUniqueId())) {
            longCacheValueClient.put(CachePrefixEnum.EXCHANGE_ORG_ID_BIND.getCode() + request.getUniqueId(), orgId);
        }
        Map<String, MessageExchange> exchangeMap = cacheValueClient.get(CachePrefixEnum.LOCAL_MQ_EXCHANGE_LIST.getCode() + orgId);
        if (Objects.isNull(exchangeMap)) {
            exchangeMap = new HashMap<>();
        }
        if (Objects.nonNull(exchangeMap.get(request.getUniqueId()))) {
            return ResponseResult.error("交换机已存在");
        }

        LocalDateTime now = LocalDateTime.now();
        MessageExchange messageExchange = BeanUtil.copyProperties(request, MessageExchange.class, "arguments");
        messageExchange.setArguments(JSON.toJSONString(request.getArguments()));
        if (StringUtils.isEmpty(messageExchange.getUniqueId())) {
            messageExchange.setUniqueId(UUID.randomUUID().toString());
        }
        if (Objects.isNull(messageExchange.getOrgId())) {
            messageExchange.setOrgId(orgId);
        }
        if (Objects.isNull(messageExchange.getUserId())) {
            messageExchange.setUserId(CurrentUser.getUserId());
        }
        if (Objects.isNull(messageExchange.getCreatedAt())) {
            messageExchange.setCreatedAt(now);
        }
        if (Objects.isNull(messageExchange.getUpdatedAt())) {
            messageExchange.setUpdatedAt(now);
        }
        if (request.getPersistence()) {
            // 持久化存储进入数据库
            messageExchange.setFixed(Objects.nonNull(request.getInit()) && request.getInit());
            messageExchangeRepository.save(messageExchange);
        }
        // 存储进入redis
        exchangeMap.put(messageExchange.getUniqueId(), messageExchange);
        cacheValueClient.put(CachePrefixEnum.LOCAL_MQ_EXCHANGE_LIST.getCode() + orgId, exchangeMap);
        longCacheValueClient.put(CachePrefixEnum.EXCHANGE_ORG_ID_BIND.getCode() + messageExchange.getUniqueId(), messageExchange.getOrgId());
        localMqClient.addExchange(messageExchange.getUniqueId());
        return ResponseResult.success(messageExchange);
    }

    @Override
    @Transactional
    public ResponseResult delete(List<String> uniqueIdList) {
        Long orgId = CurrentUser.getOrganizationId();
        List<MessageExchange> exchangeList = messageExchangeRepository
                .selectList(MessageExchangeQuery.builder().uniqueIdList(uniqueIdList).build());
        for (MessageExchange exchange : exchangeList) {
            if (Objects.nonNull(exchange.getFixed()) && exchange.getFixed()) {
                return ResponseResult.error("固定交换机不能删除");
            }
        }

        // 删除数据库的交换机和绑定数据
        messageExchangeRepository.removeByUniqueIdList(uniqueIdList);
        messageBindRepository.removeByExchangeUniqueIdList(uniqueIdList);

        // 删除redis中的数据
        Map<String, MessageExchange> exchangeMap = cacheValueClient.get(CachePrefixEnum.LOCAL_MQ_EXCHANGE_LIST.getCode()
                + orgId);
        if (Objects.nonNull(exchangeMap)) {
            for (String uniqueId : uniqueIdList) {
                exchangeMap.remove(uniqueId);
                longCacheValueClient.evict(CachePrefixEnum.EXCHANGE_ORG_ID_BIND.getCode() + uniqueId);
            }
        }
        cacheValueClient.put(CachePrefixEnum.LOCAL_MQ_EXCHANGE_LIST.getCode() + orgId, exchangeMap);

        // 删除bind数据
        localBindService.deleteAllByExchange(uniqueIdList);
        localMqClient.removeExchangeList(uniqueIdList);

        return ResponseResult.success();
    }

    @Override
    public ResponseResult detail(String uniqueId, Boolean getDto) {
        Long orgId = CurrentUser.getOrganizationId();

        Map<String, MessageExchange> exchangeMap = cacheValueClient.get(CachePrefixEnum.LOCAL_MQ_EXCHANGE_LIST.getCode()
                + orgId);
        if (Objects.isNull(getDto) || getDto) {
            List<MessageExchangeDto> dataList = exchangeMap.values().stream().filter(x -> {
                return x.getUniqueId().equals(uniqueId);
            }).map(x -> {
                MessageExchangeDto dto = BeanUtil.copyProperties(x, MessageExchangeDto.class);
                dto.setArguments(JSON.parseObject(x.getArguments(), Map.class));
                return dto;
            }).collect(Collectors.toList());
            return ResponseResult.success(CollectionUtils.isNotEmpty(dataList) ? dataList.get(0) : null);
        } else {
            List<MessageExchange> dataList = exchangeMap.values().stream().filter(x -> {
                return x.getUniqueId().equals(uniqueId);
            }).collect(Collectors.toList());
            return ResponseResult.success(CollectionUtils.isNotEmpty(dataList) ? dataList.get(0) : null);
        }
    }

    @Override
    public ResponseResult sendMessage(ExchangeSendMessageRequest request) {
        localMqClient.sendMessage(request.getExchangeUniqueId(), request.getRoutingKey(), request.getMessage());
        return ResponseResult.success();
    }
}
