package com.fkl.tasklet.message.application.config;

import com.alibaba.fastjson2.JSON;
import com.fkl.tasklet.auth.api.facade.AuthOrganizationFacade;
import com.fkl.tasklet.auth.domain.entity.AuthOrganization;
import com.fkl.tasklet.common.config.cache.CacheValueClient;
import com.fkl.tasklet.common.enums.CachePrefixEnum;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.dto.MessageBindDto;
import com.fkl.tasklet.message.api.dto.MessageExchangeDto;
import com.fkl.tasklet.message.api.dto.MessageQueueDto;
import com.fkl.tasklet.message.api.request.ExchangeListRequest;
import com.fkl.tasklet.message.api.request.QueueListRequest;
import com.fkl.tasklet.message.application.config.client.MqClient;
import com.fkl.tasklet.message.application.service.MessageBindService;
import com.fkl.tasklet.message.application.service.MessageExchangeService;
import com.fkl.tasklet.message.application.service.MessageQueueService;
import com.fkl.tasklet.message.domain.entity.*;
import com.fkl.tasklet.message.domain.repository.MessageContentRepository;
import com.fkl.tasklet.message.infrastructure.mapper.MessageBindMapper;
import com.fkl.tasklet.message.infrastructure.mapper.MessageExchangeMapper;
import com.fkl.tasklet.message.infrastructure.mapper.MessageQueueMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author fkl
 * @since 2025/11/20 21:02
 */
@Component
@Slf4j
public class MqLifecycleConfig implements ApplicationListener<ContextClosedEvent> {

    @Value("${tasklet.mq.persistence:true}")
    private Boolean persistence;

    @Resource
    private MessageExchangeMapper messageExchangeMapper;

    @Resource
    private MessageQueueMapper messageQueueMapper;

    @Resource
    private MessageBindMapper messageBindMapper;

    @Resource
    private MessageExchangeService messageExchangeService;

    @Resource
    private MessageQueueService messageQueueService;

    @Resource
    private MessageBindService messageBindService;

    @Resource
    private AuthOrganizationFacade authOrganizationFacade;

    @Resource
    private MessageContentRepository messageContentRepository;

    @Resource
    private MqClient mqClient;

    @Resource
    private CacheValueClient<String, Map<String, List<MessageBind>>> cacheValueClient;

    @Value("${tasklet.mq.type:local}")
    private String mqType;

    @Value("${tasklet.cache-type:redis}")
    private String cacheType;

    @PostConstruct
    public void init() {
        List<MessageBind> bindList = messageBindMapper.selectList(null);
        if (persistence) {
            List<MessageExchange> exchangeList = messageExchangeMapper.selectList(null);
            exchangeList.forEach(exchange -> {
                MessageExchangeDto dto = new MessageExchangeDto();
                BeanUtils.copyProperties(exchange, dto);
                dto.setPersistence(false);
                dto.setArguments(JSON.parseObject(exchange.getArguments(), Map.class));
                messageExchangeService.add(dto);
                log.info("init mq exchange:{}", dto.getUniqueId());
            });
            List<MessageQueue> queueList = messageQueueMapper.selectList(null);
            queueList.forEach(queue -> {
                MessageQueueDto dto = new MessageQueueDto();
                BeanUtils.copyProperties(queue, dto);
                dto.setPersistence(false);
                dto.setArguments(JSON.parseObject(queue.getArguments(), Map.class));
                messageQueueService.add(dto);
                log.info("init mq queue:{}", dto.getUniqueId());
            });
            bindList.forEach(bind -> {
                MessageBindDto dto = new MessageBindDto();
                BeanUtils.copyProperties(bind, dto);
                dto.setPersistence(false);
                messageBindService.add(dto);
                log.info("init mq bind:{}", dto.getUniqueId());
            });
            // 初始化未消费的消息
            List<MessageContent> contentList = messageContentRepository.selectNotConsumed();
            if (CollectionUtils.isNotEmpty(contentList)) {
                Set<String> exchangeUniqueIdAndRoutingKeyList = contentList.stream().filter(content -> {
                    return StringUtils.isEmpty(content.getQueueUniqueId());
                }).collect(Collectors.groupingBy(content -> {
                    return content.getExchangeUniqueId() + "_" + content.getRoutingKey();
                })).keySet();
                Map<String, String> queueMap = mqClient.getQueueList(exchangeUniqueIdAndRoutingKeyList);
                contentList.forEach(content -> {
                    if (StringUtils.isEmpty(content.getQueueUniqueId())) {
                        content.setQueueUniqueId(queueMap.get(content.getExchangeUniqueId() + "_" + content.getRoutingKey()));
                    }
                });
                // 分组进行批量初始化
                Map<String, List<MessageContent>> initMap = contentList.stream().collect(Collectors.groupingBy(MessageContent::getQueueUniqueId, Collectors.collectingAndThen(
                        Collectors.toList(),
                        messages -> messages.stream()
                                .sorted(Comparator.comparing(MessageContent::getCreatedAt).reversed())
                                .toList()
                )));
                initMap.forEach((queueUniqueId, initList) -> {
                    mqClient.initMessage(queueUniqueId, initList.stream().map(initData -> {
                        return JSON.toJSONString(MqMessageEntity.builder()
                                .uniqueId(initData.getUniqueId())
                                .exchangeUniqueId(initData.getExchangeUniqueId())
                                .routingKey(initData.getRoutingKey())
                                .sendTime(initData.getCreatedAt())
                                .build());
                    }).collect(Collectors.toList()));
                });
            }
        }
        // 初始化组织固定绑定队列数据
        List<MessageBind> fixedBindList = bindList.stream().filter(bind -> {
            return Objects.nonNull(bind.getFixed()) && bind.getFixed();
        }).collect(Collectors.toList());
        addBindFixedData(fixedBindList);
        log.info("init mq success");
    }

    public void addBindFixedData(List<MessageBind> fixedBindList) {
        if (CollectionUtils.isNotEmpty(fixedBindList)) {
            Map<String, List<MessageBind>> orgBindMap = fixedBindList.stream()
                    .collect(Collectors.groupingBy(x -> {
                        return String.valueOf(x.getOrgId());
                    }));
            Map<String, List<MessageBind>> orgFixedBindMap = cacheValueClient.get(CachePrefixEnum.MESSAGE_FIXED_BIND.getCode());
            if (Objects.isNull(orgFixedBindMap)) {
                orgFixedBindMap = new HashMap<>();
            }
            Map<String, List<MessageBind>> finalOrgFixedBindMap = orgFixedBindMap;
            orgBindMap.forEach((key, value) -> {
                List<MessageBind> orgFixedBindList = finalOrgFixedBindMap.get(key);
                if (CollectionUtils.isEmpty(orgFixedBindList)) {
                    orgFixedBindList = new ArrayList<>();
                }
                orgFixedBindList.addAll(value);
                finalOrgFixedBindMap.put(key, orgFixedBindList);
            });
            cacheValueClient.put(CachePrefixEnum.MESSAGE_FIXED_BIND.getCode(), orgFixedBindMap);
        }
    }

    public void destroy() {
        ResponseResult<List<AuthOrganization>> orgResult = authOrganizationFacade.selectAll();
        if (!orgResult.isSuccess()) {
            log.error("destroy mq error:{}", orgResult.getMessage());
        }
        List<AuthOrganization> dataList = orgResult.getData();

        if ("redis".equals(cacheType)) {
            cacheValueClient.evict(CachePrefixEnum.MESSAGE_FIXED_BIND.getCode());
        }

        if ("local".equals(mqType) && "redis".equals(cacheType)) {
            log.info("开始删除local中的队列数据");
            // 删除redis中的本地队列数据
            for (AuthOrganization organization : dataList) {
                ResponseResult<List<MessageExchange>> exchangeResult = messageExchangeService.list(ExchangeListRequest.builder().orgId(organization.getId()).build(), false);
                ResponseResult<List<MessageQueue>> queueResult = messageQueueService.list(QueueListRequest.builder().orgId(organization.getId()).build(), false);
                if (!exchangeResult.isSuccess()) {
                    log.error("destroy mq error:{}", exchangeResult.getMessage());
                    continue;
                }
                if (!queueResult.isSuccess()) {
                    log.error("destroy mq error:{}", queueResult.getMessage());
                    continue;
                }

                cacheValueClient.evict(CachePrefixEnum.LOCAL_MQ_EXCHANGE_LIST.getCode() + organization.getId());
                cacheValueClient.evict(CachePrefixEnum.LOCAL_MQ_QUEUE_LIST.getCode() + organization.getId());
                for (MessageExchange exchange : exchangeResult.getData()) {
                    cacheValueClient.evict(CachePrefixEnum.LOCAL_MQ_ORG_EXCHANGE_BIND_LIST.getCode() + exchange.getUniqueId() + "_" + organization.getId());
                    cacheValueClient.evict(CachePrefixEnum.EXCHANGE_ORG_ID_BIND.getCode() + exchange.getUniqueId());
                }
                List<MessageQueue> queueList = queueResult.getData();
                for (MessageQueue queue : queueList) {
                    cacheValueClient.evict(CachePrefixEnum.LOCAL_MQ_ORG_QUEUE_BIND_LIST.getCode() + queue.getUniqueId() + "_" + organization.getId());
                }
            }
            log.info("destroy mq success");
        } else if ("redis".equals(mqType) && "redis".equals(cacheType)) {
            log.info("开始删除redis中的队列数据");
            // 删除redis的数据
            for (AuthOrganization organization : dataList) {
                ResponseResult<List<MessageExchange>> exchangeResult = messageExchangeService.list(ExchangeListRequest.builder()
                        .orgId(organization.getId()).build(), false);
                ResponseResult<List<MessageQueue>> queueResult = messageQueueService.list(QueueListRequest.builder()
                        .orgId(organization.getId()).build(), false);
                if (!exchangeResult.isSuccess()) {
                    log.error("destroy mq error:{}", exchangeResult.getMessage());
                    continue;
                }
                if (!queueResult.isSuccess()) {
                    log.error("destroy mq error:{}", queueResult.getMessage());
                    continue;
                }
                cacheValueClient.evict(CachePrefixEnum.REDIS_MQ_ORG_EXCHANGE_LIST.getCode() + organization.getId());
                cacheValueClient.evict(CachePrefixEnum.REDIS_MQ_ORG_QUEUE_LIST.getCode() + organization.getId());

                for (MessageExchange exchange : exchangeResult.getData()) {
                    cacheValueClient.evict(CachePrefixEnum.REDIS_MQ_ORG_EXCHANGE_BIND_LIST.getCode() + exchange.getUniqueId() + "_" + organization.getId());
                    cacheValueClient.evict(CachePrefixEnum.REDIS_MQ_EXCHANGE.getCode() + exchange.getUniqueId());
                    cacheValueClient.evict(CachePrefixEnum.EXCHANGE_ORG_ID_BIND.getCode() + exchange.getUniqueId());
                }
                for (MessageQueue queue : queueResult.getData()) {
                    cacheValueClient.evict(CachePrefixEnum.REDIS_MQ_ORG_QUEUE_BIND_LIST.getCode() + queue.getUniqueId() + "_" + organization.getId());
                    cacheValueClient.evict(CachePrefixEnum.REDIS_MQ_QUEUE.getCode() + queue.getUniqueId());
                }
            }
            log.info("destroy mq success");
        }
    }

    /*
     * 监听关闭事件，这样在redis被销毁前执行
     * */
    @Override
    public void onApplicationEvent(ContextClosedEvent event) {
        destroy();
    }
}
