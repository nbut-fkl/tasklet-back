package com.fkl.tasklet.job.application.service;

import com.fkl.tasklet.common.utils.CronUtils;
import com.fkl.tasklet.job.domain.entity.JobExecutor;
import com.fkl.tasklet.job.domain.entity.JobProject;
import com.fkl.tasklet.job.domain.entity.JobScheduled;
import com.fkl.tasklet.job.domain.repository.JobExecutorRepository;
import com.fkl.tasklet.job.domain.repository.JobProjectGroupsRepository;
import com.fkl.tasklet.job.domain.repository.JobProjectsRepository;
import com.fkl.tasklet.job.domain.repository.JobScheduledRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.quartz.CronExpression;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Slf4j
public class JobScheduleHelper {
    @Resource
    private JobScheduledRepository jobScheduledRepository;
    @Resource
    private JobProjectsRepository jobProjectsRepository;
    @Resource
    private JobProjectGroupsRepository jobProjectGroupsRepository;
    private static final long HEARTBEAT_TIMEOUT_MILLIS = 30;
    @Resource
    private JobScheduleAsyncHelper jobScheduleAsyncHelper;
    @Resource
    private JobExecutorRepository jobExecutorRepository;

    /*
     * 心跳检测
     * */
    @Scheduled(fixedDelay = 10_000)
    public void checkHeartbeatTimeout() {
        LocalDateTime timeoutThreshold = LocalDateTime.now()
                .minusSeconds(HEARTBEAT_TIMEOUT_MILLIS);
        // 查找所有 AUTO_REGISTER 类型、未删除、且心跳超时的任务
        List<JobScheduled> timeoutJobs = jobScheduledRepository
                .selectAutoRegisteredJobsWithLastHeartbeatBefore(timeoutThreshold);
        List<JobExecutor> timeoutExecutors = jobExecutorRepository.selectAutoRegisteredJobsWithLastHeartbeatBefore(timeoutThreshold);
        if (CollectionUtils.isEmpty(timeoutJobs) && CollectionUtils.isEmpty(timeoutExecutors)) {
            return;
        }

        if (!CollectionUtils.isEmpty(timeoutExecutors)) {
            jobExecutorRepository.removeByIds(timeoutExecutors.stream().map(JobExecutor::getId).collect(Collectors.toList()));
        }
        List<Long> removeProjectIds = new ArrayList<>();
        List<Long> removeGroupIds = new ArrayList<>();
        if (!CollectionUtils.isEmpty(timeoutJobs)) {
            List<Long> jobIds = timeoutJobs.stream()
                    .map(JobScheduled::getId)
                    .collect(Collectors.toList());
            jobScheduledRepository.removeByIds(jobIds);

            // 检查执行器对应的project、project_group 中的项目是否为空  如果为空就删除
            timeoutJobs.forEach(x -> {
                Long count = jobScheduledRepository.countByExecutorUuidAndProjectId(x.getExecutorUuid(), x.getProjectId());
                if (count == 0) {
                    removeProjectIds.add(x.getProjectId());
                }
            });
            if (!CollectionUtils.isEmpty(removeProjectIds)) {
                List<JobProject> jobProjects = jobProjectsRepository.selectByIds(removeProjectIds);
                jobProjectsRepository.removeByIds(removeProjectIds);
                jobProjects.forEach(x -> {
                    Long count = jobProjectsRepository.countByExecutorUuidAndGroupId(x.getExecutorUuid(), x.getProjectGroupId());
                    if (count == 0) {
                        removeGroupIds.add(x.getProjectGroupId());
                    }
                });
                if (!CollectionUtils.isEmpty(removeGroupIds)) {
                    jobProjectGroupsRepository.removeByIds(removeGroupIds);
                }
            }
        }

        log.info("心跳超时检测任务结束,结束的任务个数：{}，结束的项目个数：{}，结束的项目组个数：{}，结束的执行器个数：{}",
                timeoutJobs.size(), removeProjectIds.size(), removeGroupIds.size(), timeoutExecutors.size());
    }

    @Scheduled(fixedDelay = 5_000)
    public void updateNextTriggerTime() {
        Date now = new Date();
        List<JobScheduled> dataList = jobScheduledRepository.selectByTriggerTimeLeNow(now);
        if (CollectionUtils.isEmpty(dataList)) {
            return;
        }
        if (!CollectionUtils.isEmpty(dataList)) {
            dataList.forEach(x -> {
                x.setNextTriggerTime(CronUtils.getNextTriggerTime(x.getCronExpression(), timeZone, now, null));
                scheduleJobImmediately(x);
            });
        }
        jobScheduledRepository.saveOrUpdate(dataList);
        log.info("更新下次触发时间任务结束，更新了{}个任务", dataList.size());
    }

    // 时间轮大小（60秒）
    private final int ringSize = 60;

    // 时间轮：slot -> taskId list
    private final Map<Integer, List<JobScheduled>> ringData = new ConcurrentHashMap<>();

    @Value("${tasklet.time-zone:Asia/Shanghai}")
    private String timeZone;

    // 线程控制
    private volatile boolean scheduleThreadToStop = false;
    private volatile boolean ringThreadToStop = false;
    private Thread scheduleThread;
    private Thread ringThread;

    // ===== 启动 =====
    @PostConstruct
    public void start() {
        initRingData();
        sendScheduledJobs();      // 快线程
        checkScheduledJobs();     // 慢线程
    }

    // ===== 停止 =====
    @PreDestroy
    public void stop() {
        scheduleThreadToStop = true;
        ringThreadToStop = true;
        if (scheduleThread != null) {
            scheduleThread.interrupt();
        }
        if (ringThread != null) {
            ringThread.interrupt();
        }
    }

    // 初始化所有槽位
    private void initRingData() {
        for (int i = 0; i < ringSize; i++) {
            ringData.put(i, new ArrayList<>());
        }
    }

    // ========== 快线程：每秒执行 ==========
    public void sendScheduledJobs() {
        ringThread = new Thread(() -> {
            while (!ringThreadToStop) {
                try {
                    // 精确对齐到下一整秒
                    long now = System.currentTimeMillis();
                    long nextSecondTime = ((now / 1000) + 1) * 1000;
                    Thread.sleep(nextSecondTime - now);

                    int currentSlot = (int) (System.currentTimeMillis() / 1000 % ringSize);

                    List<JobScheduled> jobScheduleds = ringData.get(currentSlot);
                    if (!CollectionUtils.isEmpty(jobScheduleds)) {
                        // 复制一份，避免并发修改
                        List<JobScheduled> copy = new ArrayList<>(jobScheduleds);
                        // 异步触发
                        jobScheduleAsyncHelper.triggerJobs(copy);
                        // 清空内容，但保留槽位 key
                        jobScheduleds.clear();
                    }
                } catch (InterruptedException e) {
                    if (!ringThreadToStop) {
                        log.warn("快线程被中断");
                    }
                    break;
                } catch (Exception e) {
                    log.error("快线程执行异常", e);
                }
            }
            log.info("快线程已停止");
        }, "TimingWheel-RingThread");
        ringThread.setDaemon(true);
        ringThread.start();
    }

    // ========== 慢线程：每5秒预计算 ==========
    public void checkScheduledJobs() {
        scheduleThread = new Thread(() -> {
            while (!scheduleThreadToStop) {
                try {
                    long now = System.currentTimeMillis();
                    // ✅ 关键修改：从 now 开始，而不是 now + 5000！
                    long startRange = now + 1;          // 包含当前时刻
                    long endRange = now + 60000;    // 60秒后

                    refreshNextValidTimeAndLoadToRing(startRange, endRange);

                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    if (!scheduleThreadToStop) {
                        log.warn("慢线程被中断");
                    }
                    break;
                } catch (Exception e) {
                    log.error("慢线程执行异常", e);
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException ignored) {
                    }
                }
            }
            log.info("慢线程已停止");
        }, "TimingWheel-ScheduleThread");
        scheduleThread.setDaemon(true);
        scheduleThread.start();
    }

    // 不再全量覆盖！只更新未来 [startRange, endRange) 对应的 slots
    private void refreshNextValidTimeAndLoadToRing(long startRange, long endRange) {
        long now = startRange; // 实际调用时应为 now + 1

        // 1. 确定哪些 slot 属于 [startRange, endRange) 范围
        Set<Integer> slotsToRefresh = new HashSet<>();
        for (long t = startRange; t < endRange; t += 1000) {
            int slot = (int) ((t / 1000) % ringSize);
            slotsToRefresh.add(slot);
        }

        // 2. 为这些 slot 构建新的任务集合（从数据库查）
        Map<Integer, Set<Long>> newSlotJobIds = new HashMap<>();
        for (int slot : slotsToRefresh) {
            newSlotJobIds.put(slot, new HashSet<>());
        }

        // 3. 查询任务
        List<JobScheduled> jobScheduleds = jobScheduledRepository.selectByRange(startRange, endRange);
        for (JobScheduled job : jobScheduleds) {
            if (job.getId() == null || job.getCronExpression() == null || job.getStatus() != 1) {
                continue; // 跳过无效或未启用任务
            }

            try {
                CronExpression cron = new CronExpression(job.getCronExpression());
                cron.setTimeZone(TimeZone.getTimeZone(timeZone));

                Date last = new Date(now - 1); // 从 now 开始找
                for (int i = 0; i < 100; i++) {
                    Date next = cron.getNextValidTimeAfter(last);
                    if (next == null || next.getTime() >= endRange) {
                        break;
                    }

                    long nextMs = next.getTime();
                    if (nextMs < startRange) {
                        last = next;
                        continue;
                    }

                    int slot = (int) (nextMs / 1000 % ringSize);
                    if (slotsToRefresh.contains(slot)) {
                        newSlotJobIds.get(slot).add(job.getId());
                    }
                    last = next;
                }
            } catch (ParseException e) {
                log.error("Cron解析失败, jobId={}", job.getId(), e);
            }
        }

        // 4. 原子性地更新这些 slot：先清空，再添加（按 jobId 去重）
        synchronized (ringData) {
            for (int slot : slotsToRefresh) {
                List<JobScheduled> currentList = ringData.get(slot);
                if (currentList == null) {
                    continue;
                }

                // 保留当前 slot 中“不在新快照中”的任务？不！直接重建
                // 因为我们只关心 [startRange, endRange) 内的任务
                List<JobScheduled> newList = new ArrayList<>();

                // 从数据库结果中重建（需要 jobId -> JobScheduled 映射）
                // 所以我们得先建立映射
                Map<Long, JobScheduled> jobMap = jobScheduleds.stream()
                        .collect(Collectors.toMap(JobScheduled::getId, Function.identity()));

                for (Long jobId : newSlotJobIds.get(slot)) {
                    JobScheduled job = jobMap.get(jobId);
                    if (job != null) {
                        newList.add(job);
                    }
                }

                // 替换该 slot 的内容
                currentList.clear();
                currentList.addAll(newList);
            }
        }
    }

    public void scheduleJobImmediately(JobScheduled job) {
        if (job == null || job.getCronExpression() == null) {
            return;
        }

        try {
            CronExpression cron = new CronExpression(job.getCronExpression());
            cron.setTimeZone(TimeZone.getTimeZone(timeZone));

            long now = System.currentTimeMillis();
            // 计算未来 0~60 秒内的所有触发点（重点：包含 0~5 秒！）
            Date last = new Date(now);
            for (int i = 0; i < 20; i++) { // 防止死循环
                Date next = cron.getNextValidTimeAfter(last);
                if (next == null || next.getTime() - now > 60_000) {
                    break;
                }

                long offsetMs = next.getTime() - now;
                long offsetSec = offsetMs / 1000;

                // 只处理 0 ~ 59 秒（整个时间轮范围）
                if (offsetSec >= 0 && offsetSec < ringSize) {
                    long baseSecond = now / 1000;
                    int slot = (int) ((baseSecond + offsetSec) % ringSize);

                    // 线程安全地添加（使用 synchronized 或 replace 整个 list）
                    synchronized (ringData) {
                        List<JobScheduled> list = ringData.get(slot);
                        // 去重：按 jobId
                        boolean exists = list.stream().anyMatch(j -> Objects.equals(j.getId(), job.getId()));
                        if (!exists) {
                            list.add(job);
                        }
                    }
                }

                last = next;
            }
        } catch (ParseException e) {
            log.error("Cron解析失败，jobId={}", job.getId(), e);
        }
    }

    public void removeJob(Long jobId) {
        ringData.forEach((slot, list) -> {
            list.removeIf(job -> Objects.equals(job.getId(), jobId));
        });
    }
}