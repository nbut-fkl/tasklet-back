package com.fkl.tasklet.job.application.service.glue;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.common.utils.ExecutorHttpUtil;
import com.fkl.tasklet.job.api.dto.GlueCheckDto;
import com.fkl.tasklet.job.api.dto.GlueTriggerDto;
import com.fkl.tasklet.job.application.service.RoutingHandler;
import com.fkl.tasklet.job.domain.entity.JobScheduled;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

@Component
@Slf4j
public abstract class AbstractGlueHandler {

    @Resource
    @Qualifier("glueCheckExecutor")
    private ExecutorService executor;

    @Resource
    private RoutingHandler routingHandler;

    /*
     * glue在创建/修改完整之后执行的任务
     * */
    public abstract ResponseResult compile(JobScheduled jobScheduled);

    /*
     * glue执行的时候的任务
     * */
    public ResponseResult trigger(JobScheduled jobScheduled, String handlerUniqueId) {
        GlueTriggerDto dto = new GlueTriggerDto();
        dto.setUniqueId(handlerUniqueId);
        dto.setExecutorUuid(jobScheduled.getExecutorUuid());
        dto.setClassPath(jobScheduled.getJobPath());
        dto.setInitContext(jobScheduled.getInitParams());
        dto.setPreProcessContext(jobScheduled.getPreParams());
        dto.setProcessContext(jobScheduled.getProcessParams());
        dto.setPostProcessContext(jobScheduled.getPostParams());
        dto.setKillContext(jobScheduled.getKillParams());
        dto.setJobId(jobScheduled.getId());
        dto.setGlueSource(jobScheduled.getGlueSource());
        dto.setBeanName(jobScheduled.getGlueBeanName());
        dto.setClassName(jobScheduled.getJobHandler());
        dto.setGlueUpdateTime(jobScheduled.getGlueUpdateTime());
        dto.setGlueType(jobScheduled.getGlueType());
        dto.setBlockHandle(jobScheduled.getBlockHandle());
        dto.setRouting(jobScheduled.getRouting());
        dto.setTimeoutPeriod(jobScheduled.getTimeoutPeriod());
        routingHandler.triggerRouting(dto, jobScheduled, "/tasklet/glue/trigger");
        return ResponseResult.success();
    }

    public ResponseResult check(String glueSource, String executorAddress) {
        GlueCheckDto dto = new GlueCheckDto();
        dto.setGlueSource(glueSource);
        try {
            String[] addressList = executorAddress.split(";");
            List<CompletableFuture<ResponseResult>> futures = new ArrayList<>();
            for (String address : addressList) {
                CompletableFuture<ResponseResult> future = CompletableFuture.supplyAsync(() -> {
                    try {
                        ResponseResult result = ExecutorHttpUtil.post(address + "/tasklet/glue/check", null, dto, null);
                        return result;
                    } catch (Exception e) {
                        log.warn("gule校验失败，执行器地址：{}，错误原因：{}", address, e.getMessage());
                        return ResponseResult.error("gule校验失败，执行器地址：{}，错误原因：{}", address, e.getMessage());
                    }
                }, executor);
                futures.add(future);
            }

            List<String> errorList = futures.stream()
                    .map(CompletableFuture::join)
                    .filter(ResponseResult::isSuccess)
                    .map(result -> result.getMessage())
                    .collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(errorList)) {
                return ResponseResult.error(errorList.toString());
            }
        } catch (Exception e) {
            log.error(e.getLocalizedMessage());
            return ResponseResult.error(e.getLocalizedMessage());
        }

        return ResponseResult.success();
    }
}
