package com.fkl.tasklet.message.application.service.impl.exchange;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson2.JSON;
import com.fkl.tasklet.common.config.cache.CacheValueClient;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.enums.CachePrefixEnum;
import com.fkl.tasklet.common.exception.BizException;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.dto.MessageExchangeDto;
import com.fkl.tasklet.message.api.request.ExchangeListRequest;
import com.fkl.tasklet.message.api.request.ExchangeSendMessageRequest;
import com.fkl.tasklet.message.application.config.client.RabbitmqMqClient;
import com.fkl.tasklet.message.application.service.MessageExchangeService;
import com.fkl.tasklet.message.application.utils.RabbitMqHttpUtil;
import com.fkl.tasklet.message.domain.entity.MessageExchange;
import com.fkl.tasklet.message.domain.httpRequest.CreateRabbitmqExchangeRequest;
import com.fkl.tasklet.message.domain.httpResponse.GetRabbitMqExchangeResponse;
import com.fkl.tasklet.message.domain.query.MessageExchangeQuery;
import com.fkl.tasklet.message.domain.repository.MessageBindRepository;
import com.fkl.tasklet.message.domain.repository.MessageExchangeRepository;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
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
@ConditionalOnProperty(name = "tasklet.mq.type", havingValue = "rabbitmq")
@Slf4j
public class RabbitMqExchangeServiceImpl implements MessageExchangeService {
    @Resource
    private MessageExchangeRepository messageExchangeRepository;
    @Resource
    private MessageBindRepository messageBindRepository;
    @Resource
    private RabbitMqHttpUtil rabbitMqHttpUtil;
    @Resource
    private RabbitmqMqClient rabbitmqMqClient;
    @Resource
    private CacheValueClient<String, Long> longCacheValueClient;

    @Override
    public ResponseResult list(ExchangeListRequest request, Boolean getDto) {
        ResponseResult<List<GetRabbitMqExchangeResponse>> result = rabbitMqHttpUtil.getExchangeList();
        if (!result.isSuccess()) {
            return ResponseResult.error("查询交换机列表数据失败");
        }

        if (Objects.isNull(getDto) || getDto) {
            List<MessageExchangeDto> dataList = result.getData().stream().map(x -> {
                MessageExchange messageExchange = x.getMessageExchange();
                MessageExchangeDto dto = BeanUtil.copyProperties(messageExchange, MessageExchangeDto.class, "arguments");
                dto.setArguments(JSON.parseObject(messageExchange.getArguments(), Map.class));
                return dto;
            }).filter(x -> {
                if (StringUtils.isNotEmpty(request.getName())) {
                    return x.getName().contains(x.getName());
                }
                return true;
            }).collect(Collectors.toList());
            return ResponseResult.success(dataList);
        } else {
            List<MessageExchange> dataList = result.getData().stream().map(x -> {
                MessageExchange messageExchange = x.getMessageExchange();
                return messageExchange;
            }).filter(x -> {
                if (StringUtils.isNotEmpty(x.getName())) {
                    if (!x.getName().contains(x.getName())) {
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
        // 校验是否存在
        ResponseResult<GetRabbitMqExchangeResponse> detailResult = rabbitMqHttpUtil.getByExchangeName(request.getUniqueId());
        if (detailResult.isSuccess() && Objects.nonNull(detailResult.getData())) {
            return ResponseResult.error("交换机已存在");
        }

        LocalDateTime now = LocalDateTime.now();
        MessageExchange messageExchange = BeanUtil.copyProperties(request, MessageExchange.class);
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
        // 在mq创建交换机
        Map<String, Object> arguments = request.getArguments();
        if (Objects.isNull(arguments)) {
            arguments = new HashMap<>();
        }
        arguments.put("messageExchange", JSON.toJSONString(messageExchange));
        ResponseResult createResult = rabbitMqHttpUtil.createExchange(CreateRabbitmqExchangeRequest.builder()
                .arguments(arguments)
                .auto_delete(false)
                .durable(request.getPersistence())
                .internal(false)
                .type(request.getType())
                .build(), messageExchange.getUniqueId());
        if (!createResult.isSuccess()) {
            throw new BizException("创建交换机失败");
        }

        rabbitmqMqClient.addExchange(messageExchange.getUniqueId());
        longCacheValueClient.put(CachePrefixEnum.EXCHANGE_ORG_ID_BIND.getCode() + messageExchange.getUniqueId(), messageExchange.getOrgId());

        return ResponseResult.success(messageExchange);
    }

    @Override
    @Transactional
    public ResponseResult delete(List<String> uniqueIdList) {
        if (CollectionUtils.isEmpty(uniqueIdList)) {
            return ResponseResult.success();
        }
        List<MessageExchange> exchangeList = messageExchangeRepository
                .selectList(MessageExchangeQuery.builder().uniqueIdList(uniqueIdList).build());
        for (MessageExchange exchange : exchangeList) {
            if (Objects.nonNull(exchange.getFixed()) && exchange.getFixed()) {
                return ResponseResult.error("固定交换机不能删除");
            }
        }
        // 删除持久化在数据库的交换机、绑定数据
        messageExchangeRepository.removeByUniqueIdList(uniqueIdList);
        messageBindRepository.removeByExchangeUniqueIdList(uniqueIdList);

        // 删除rabbitmq数据
        for (String uniqueId : uniqueIdList) {
            ResponseResult result = rabbitMqHttpUtil.removeExchange(uniqueId);
            if (!result.isSuccess()) {
                log.error("删除交换机失败,交换机唯一ID: {}", uniqueId);
            }
            rabbitmqMqClient.deleteExchange(uniqueId);
            longCacheValueClient.evict(CachePrefixEnum.EXCHANGE_ORG_ID_BIND.getCode() + uniqueId);
        }

        return ResponseResult.success();
    }

    @Override
    public ResponseResult detail(String uniqueId, Boolean getDto) {
        ResponseResult<GetRabbitMqExchangeResponse> result = rabbitMqHttpUtil.getByExchangeName(uniqueId);
        if (!result.isSuccess()) {
            return ResponseResult.error("查询交换机数据失败");
        }
        MessageExchange messageExchange = result.getData().getMessageExchange();
        MessageExchangeDto dto = BeanUtil.copyProperties(messageExchange, MessageExchangeDto.class, "arguments");
        dto.setArguments(JSON.parseObject(messageExchange.getArguments(), Map.class));

        return ResponseResult.success(dto);
    }

    @Override
    public ResponseResult sendMessage(ExchangeSendMessageRequest request) {
        rabbitmqMqClient.sendMessage(request.getExchangeUniqueId(), request.getRoutingKey(), request.getMessage());
        return ResponseResult.success();
    }

}
