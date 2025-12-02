package com.fkl.tasklet.job.application.utils;

import java.util.*;

/**
 * 一致性哈希算法实现（带虚拟节点）
 */
public class ConsistentHashing<T> {

    // 虚拟节点数量（每个真实节点对应多少个虚拟节点）
    private final int virtualNodeCount;
    
    // 哈希环：TreeMap 保证 key（哈希值）有序，便于顺时针查找
    private final TreeMap<Long, T> circle = new TreeMap<>();
    
    // 真实节点列表（用于重新构建时避免重复）
    private final List<T> realNodes = new ArrayList<>();

    /**
     * 构造函数
     * @param virtualNodeCount 每个真实节点的虚拟节点数，建议 100~200
     */
    public ConsistentHashing(int virtualNodeCount) {
        this.virtualNodeCount = virtualNodeCount;
    }

    /**
     * 添加一个真实节点
     */
    public void addNode(T node) {
        if (realNodes.contains(node)) {
            return; // 避免重复添加
        }
        realNodes.add(node);
        for (int i = 0; i < virtualNodeCount; i++) {
            long hash = hash(node.toString() + "##" + i);
            circle.put(hash, node);
        }
    }

    /**
     * 移除一个真实节点
     */
    public void removeNode(T node) {
        realNodes.remove(node);
        for (int i = 0; i < virtualNodeCount; i++) {
            long hash = hash(node.toString() + "##" + i);
            circle.remove(hash);
        }
    }

    /**
     * 根据 key 获取对应的节点
     */
    public T getNode(String key) {
        if (circle.isEmpty()) {
            return null;
        }
        long hash = hash(key);
        // ceilingEntry: 返回 >= hash 的第一个条目（顺时针方向）
        Map.Entry<Long, T> entry = circle.ceilingEntry(hash);
        if (entry == null) {
            // 未找到，则绕回环开头（取第一个）
            entry = circle.firstEntry();
        }
        return entry.getValue();
    }

    /**
     * FNV-1a 哈希算法（64位），分布均匀且速度快
     */
    private long hash(String key) {
        final long p = 1099511628211L;
        long hash = 0xcbf29ce484222325L;
        for (int i = 0; i < key.length(); i++) {
            hash ^= key.charAt(i);
            hash *= p;
        }
        // 保证非负（TreeMap 支持负数，但通常用正数更直观）
        return hash >= 0 ? hash : -hash;
    }

    // ------------------ 辅助方法（用于测试） ------------------

    public Set<T> getAllRealNodes() {
        return new HashSet<>(realNodes);
    }

    public int getVirtualNodeCount() {
        return virtualNodeCount;
    }

    public int getCircleSize() {
        return circle.size();
    }
}