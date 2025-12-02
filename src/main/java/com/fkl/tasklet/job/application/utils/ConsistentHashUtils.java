package com.fkl.tasklet.job.application.utils;

import com.fkl.tasklet.job.domain.entity.JobScheduled;
import com.fkl.tasklet.job.domain.query.JobScheduledQuery;
import com.fkl.tasklet.job.domain.repository.JobScheduledRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 执行器路由管理器：通过执行器ID获取最优服务器地址（一致性哈希）
 */
@Component
@Data
@Slf4j
public class ConsistentHashUtils {

    @Resource
    private JobScheduledRepository jobScheduledRepository;

    // 缓存：executorId -> 对应的一致性哈希环
    private final Map<String, ConsistentHashing<String>> ringCache = new ConcurrentHashMap<>();

    // 虚拟节点数量（建议100~200）
    private final int virtualNodeCount = 100;

    /**
     * 注册或更新一个执行器的服务器地址列表
     *
     * @param executorId 执行器唯一标识，如 "order-service"
     * @param addresses  该执行器当前可用的服务器地址列表，如 ["192.168.1.10:9999", ...]
     */
    public void registerExecutor(String executorId, List<String> addresses) {
        if (addresses == null || addresses.isEmpty()) {
            ringCache.remove(executorId);
            return;
        }

        // 构建新的哈希环
        ConsistentHashing<String> newRing = new ConsistentHashing<>(virtualNodeCount);
        for (String addr : addresses) {
            if (addr != null && !addr.trim().isEmpty()) {
                newRing.addNode(addr);
            }
        }

        // 更新缓存
        ringCache.put(executorId, newRing);
    }

    /**
     * 根据执行器ID和路由键（如 jobId），返回最优的服务器地址
     *
     * @param executorId 执行器ID
     * @param routingKey 路由键，用于一致性哈希（建议使用 jobId、taskId 等）
     * @return 最优服务器地址，若无则返回 null
     */
    public String select(String executorId, String routingKey) {
        ConsistentHashing<String> ring = ringCache.get(executorId);
        if (ring == null) {
            return null; // 未注册或无可用地址
        }
        return ring.getNode(routingKey);
    }

    /**
     * 获取某个执行器当前所有真实节点（用于监控/调试）
     */
    public Set<String> getExecutorNodes(String executorId) {
        ConsistentHashing<String> ring = ringCache.get(executorId);
        return ring != null ? ring.getAllRealNodes() : Collections.emptySet();
    }

    /**
     * 移除一个执行器（可选）
     */
    public void unregisterExecutor(String executorId) {
        ringCache.remove(executorId);
    }

    @PostConstruct
    public void initHash() {
        JobScheduledQuery query = new JobScheduledQuery();
        List<JobScheduled> jobScheduleds = jobScheduledRepository.selectList(query);
        for (JobScheduled jobScheduled : jobScheduleds) {
            String[] address = jobScheduled.getExecutorAddress().split(";");
            registerExecutor(String.valueOf(jobScheduled.getExecutorId()), Arrays.asList(address));
        }
        log.info("初始化一致性哈希完成");
    }
}