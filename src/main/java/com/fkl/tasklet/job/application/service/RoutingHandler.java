package com.fkl.tasklet.job.application.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.fkl.tasklet.common.config.cache.CacheValueClient;
import com.fkl.tasklet.common.enums.CachePrefixEnum;
import com.fkl.tasklet.common.enums.JobScheduledRoutingEnum;
import com.fkl.tasklet.common.enums.ResultCodeEnum;
import com.fkl.tasklet.common.exception.BizException;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.common.utils.ExecutorHttpUtil;
import com.fkl.tasklet.job.application.utils.ConsistentHashUtils;
import com.fkl.tasklet.job.domain.entity.JobScheduled;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;


/**
 *
 *
 * @author fengkailong
 * @date 2025/11/07 10:06:11
 */
@Component
@Slf4j
public class RoutingHandler {
    @Resource
    private CacheValueClient<String, String> cacheValueClient;

    @Resource
    private ConsistentHashUtils consistentHashUtils;

    private static final Random random = new Random();

    public void triggerRouting(Object request, JobScheduled jobScheduled, String baseAddress) {
        List<String> triggerAddressList = new ArrayList<>();
        String prevExecutorAddress = cacheValueClient.get(CachePrefixEnum.SCHEDULED_ROUTING_ADDRESS.getCode() + jobScheduled.getId());
        /*
         * 获得发送请求的触发器地址
         * */
        String[] executorAddressList = jobScheduled.getExecutorAddress().split(";");
        int FAILOVER_INDEX = 0;
        int BUSYOVER_INDEX = 0;

        String usedRoutingStr = cacheValueClient.get(CachePrefixEnum.SCHEDULED_ROUTING_USED.getCode() + jobScheduled.getId());
        List<UsedRouting> newUsedRoutings = new ArrayList<>();
        if (StringUtils.isEmpty(usedRoutingStr)) {
            // 使用第一次
            newUsedRoutings = Arrays.stream(executorAddressList).map(x -> {
                UsedRouting newUsedRouting = UsedRouting.builder()
                        .address(x)
                        .lastUsedTime(null)
                        .status(0)
                        .number(0L)
                        .build();
                return newUsedRouting;
            }).collect(Collectors.toList());
        } else {
            Map<String, UsedRouting> usedRoutingMap = JSON.parseArray(usedRoutingStr, UsedRouting.class).stream()
                    .collect(Collectors.toMap(key -> key.getAddress(), value -> value));
            newUsedRoutings = Arrays.stream(executorAddressList).map(x -> {
                UsedRouting usedRouting = usedRoutingMap.get(x);
                UsedRouting newUsedRouting = UsedRouting.builder()
                        .address(x)
                        .lastUsedTime(null)
                        .status(0)
                        .number(0L)
                        .build();
                if (Objects.nonNull(usedRouting)) {
                    newUsedRouting.setLastUsedTime(usedRouting.lastUsedTime);
                    newUsedRouting.setStatus(usedRouting.status);
                    newUsedRouting.setNumber(usedRouting.number);
                }
                return newUsedRouting;
            }).collect(Collectors.toList());
        }

        if (JobScheduledRoutingEnum.FIRST.getCode().equals(jobScheduled.getRouting())) {
            // 第一个
            newUsedRoutings.get(0).setLastUsedTime(System.currentTimeMillis());
            newUsedRoutings.get(0).setStatus(0);
            newUsedRoutings.get(0).setNumber(newUsedRoutings.get(0).getNumber() + 1);
            triggerAddressList.add(newUsedRoutings.get(0).getAddress());
        } else if (JobScheduledRoutingEnum.LAST.getCode().equals(jobScheduled.getRouting())) {
            newUsedRoutings.get(newUsedRoutings.size() - 1).setLastUsedTime(System.currentTimeMillis());
            newUsedRoutings.get(newUsedRoutings.size() - 1).setStatus(0);
            newUsedRoutings.get(newUsedRoutings.size() - 1).setNumber(newUsedRoutings.get(0).getNumber() + 1);
            triggerAddressList.add(newUsedRoutings.get(newUsedRoutings.size() - 1).getAddress());
        } else if (JobScheduledRoutingEnum.ROUND.getCode().equals(jobScheduled.getRouting())) {
            if (StringUtils.isEmpty(prevExecutorAddress)) {
                // 如果第一次就从头开始
                triggerAddressList.add(executorAddressList[0]);
            } else {
                int i = 0;
                for (i = 0; i < executorAddressList.length; i++) {
                    if (prevExecutorAddress.equals(executorAddressList[i])) {
                        if (i == executorAddressList.length - 1) {
                            newUsedRoutings.get(0).setLastUsedTime(System.currentTimeMillis());
                            newUsedRoutings.get(0).setStatus(0);
                            newUsedRoutings.get(0).setNumber(newUsedRoutings.get(0).getNumber() + 1);
                            triggerAddressList.add(newUsedRoutings.get(0).getAddress());
                        } else {
                            newUsedRoutings.get(i + 1).setLastUsedTime(System.currentTimeMillis());
                            newUsedRoutings.get(i + 1).setStatus(0);
                            newUsedRoutings.get(i + 1).setNumber(newUsedRoutings.get(0).getNumber() + 1);
                            triggerAddressList.add(newUsedRoutings.get(i + 1).getAddress());
                        }
                        break;
                    }
                }
                if (i == executorAddressList.length) {
                    newUsedRoutings.get(0).setLastUsedTime(System.currentTimeMillis());
                    newUsedRoutings.get(0).setStatus(0);
                    newUsedRoutings.get(0).setNumber(newUsedRoutings.get(0).getNumber() + 1);
                    triggerAddressList.add(newUsedRoutings.get(0).getAddress());
                }
            }
        } else if (JobScheduledRoutingEnum.RANDOM.getCode().equals(jobScheduled.getRouting())) {
            int index = random.nextInt(executorAddressList.length);
            newUsedRoutings.get(index).setLastUsedTime(System.currentTimeMillis());
            newUsedRoutings.get(index).setStatus(0);
            newUsedRoutings.get(index).setNumber(newUsedRoutings.get(0).getNumber() + 1);
            triggerAddressList.add(newUsedRoutings.get(index).getAddress());
        } else if (JobScheduledRoutingEnum.CONSISTENT_HASH.getCode().equals(jobScheduled.getRouting())) {
            String address = consistentHashUtils.select(String.valueOf(jobScheduled.getExecutorId()), String.valueOf(jobScheduled.getId()));
            for (int i = 0; i < executorAddressList.length; i++) {
                if (address.equals(executorAddressList[i])) {
                    newUsedRoutings.get(i).setLastUsedTime(System.currentTimeMillis());
                    newUsedRoutings.get(i).setStatus(0);
                    newUsedRoutings.get(i).setNumber(newUsedRoutings.get(0).getNumber() + 1);
                    triggerAddressList.add(newUsedRoutings.get(i).getAddress());
                    break;
                }
            }
        } else if (JobScheduledRoutingEnum.LEAST_FREQUENTLY_USED.getCode().equals(jobScheduled.getRouting())) {
            // 使用频率最低的
            newUsedRoutings.sort(Comparator.comparing(UsedRouting::getNumber));
            newUsedRoutings.get(0).setLastUsedTime(System.currentTimeMillis());
            newUsedRoutings.get(0).setStatus(0);
            newUsedRoutings.get(0).setNumber(newUsedRoutings.get(0).getNumber() + 1);
            triggerAddressList.add(newUsedRoutings.get(0).getAddress());
        } else if (JobScheduledRoutingEnum.LEAST_RECENTLY_USED.getCode().equals(jobScheduled.getRouting())) {
            // 查找最久未使用的
            newUsedRoutings.sort(Comparator.comparing(UsedRouting::getLastUsedTime));
            newUsedRoutings.get(0).setLastUsedTime(System.currentTimeMillis());
            newUsedRoutings.get(0).setStatus(0);
            newUsedRoutings.get(0).setNumber(newUsedRoutings.get(0).getNumber() + 1);
            triggerAddressList.add(newUsedRoutings.get(0).getAddress());
        } else if (JobScheduledRoutingEnum.FAILOVER.getCode().equals(jobScheduled.getRouting())) {
            // 故障转移-先从第一个开始
            FAILOVER_INDEX = 0;
            triggerAddressList.add(newUsedRoutings.get(FAILOVER_INDEX).getAddress());
        } else if (JobScheduledRoutingEnum.BUSYOVER.getCode().equals(jobScheduled.getRouting())) {
            // 忙碌转移-先从第一个开始
            BUSYOVER_INDEX = 0;
            triggerAddressList.add(newUsedRoutings.get(BUSYOVER_INDEX).getAddress());
        } else if (JobScheduledRoutingEnum.SHARDING_BROADCAST.getCode().equals(jobScheduled.getRouting())) {
            triggerAddressList.addAll(Arrays.asList(executorAddressList));
            newUsedRoutings.forEach(x -> {
                x.setLastUsedTime(System.currentTimeMillis());
                x.setNumber(x.getNumber() + 1);
                x.setStatus(0);
            });
        } else {
            log.error("路由策略匹配失败,当前路由规则：【】", jobScheduled.getRouting());
            newUsedRoutings.get(0).setLastUsedTime(System.currentTimeMillis());
            newUsedRoutings.get(0).setStatus(0);
            newUsedRoutings.get(0).setNumber(newUsedRoutings.get(0).getNumber() + 1);
            triggerAddressList.add(newUsedRoutings.get(0).getAddress());
        }

        /*
         * 发送请求
         * */
        for (int i = 0; i < triggerAddressList.size(); i++) {
            String triggerAddress = triggerAddressList.get(i);
            try {
                ResponseResult result = ExecutorHttpUtil.post(triggerAddress + baseAddress, null, request, null);
                log.info(String.valueOf("接收到执行器请求code:" + result.getCode()));
                if (result.getCode() == ResultCodeEnum.BUSYOVER.getCode()) {
                    log.info(triggerAddress + ":忙碌中");
                    BUSYOVER_INDEX = BUSYOVER_INDEX + 1;
                    if (BUSYOVER_INDEX == newUsedRoutings.size()) {
                        // 都处于忙碌状态  选择第一个执行
                        Map<String, Object> extraFields = new HashMap<>();
                        extraFields.put("excludeRouting", true);
                        ExecutorHttpUtil.post(triggerAddressList.get(BUSYOVER_INDEX) + baseAddress, null, request, extraFields);
                        break;
                    } else {
                        triggerAddressList.add(triggerAddressList.size(), newUsedRoutings.get(BUSYOVER_INDEX).getAddress());
                    }
                }
            } catch (Exception e) {
                log.error(e.getLocalizedMessage());
                // 故障转移
                if (JobScheduledRoutingEnum.FAILOVER.getCode().equals(jobScheduled.getRouting())) {
                    // 故障转移-往后增加路由
                    FAILOVER_INDEX = FAILOVER_INDEX + 1;
                    if (FAILOVER_INDEX == newUsedRoutings.size()) {
                        log.error("故障转移策略失败-全部执行器执行失败");
                        throw new BizException("故障转移策略失败-全部执行器执行失败");
                    }
                    triggerAddressList.add(triggerAddressList.size(), newUsedRoutings.get(FAILOVER_INDEX).getAddress());
                } else {
                    throw new BizException("执行器执行失败：" + e.getLocalizedMessage());
                }
            }
        }
        if (JobScheduledRoutingEnum.FAILOVER.getCode().equals(jobScheduled.getRouting())) {
            newUsedRoutings.sort(Comparator.comparing(UsedRouting::getLastUsedTime));
            newUsedRoutings.get(FAILOVER_INDEX).setLastUsedTime(System.currentTimeMillis());
            newUsedRoutings.get(FAILOVER_INDEX).setStatus(0);
            newUsedRoutings.get(FAILOVER_INDEX).setNumber(newUsedRoutings.get(0).getNumber() + 1);
            triggerAddressList.add(newUsedRoutings.get(FAILOVER_INDEX).getAddress());
        }

        /*
         * 记录
         * */
        cacheValueClient.put(CachePrefixEnum.SCHEDULED_ROUTING_ADDRESS.getCode() +
                jobScheduled.getId(), String.join(";", triggerAddressList));
        cacheValueClient.put(CachePrefixEnum.SCHEDULED_ROUTING_USED.getCode() + jobScheduled.getId(), JSON.toJSONString(newUsedRoutings));
    }


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    private static class UsedRouting {
        private String address;
        private Long lastUsedTime;
        private Long number; // 调用次数
        private int status; // 0:正常 1:异常
    }
}
