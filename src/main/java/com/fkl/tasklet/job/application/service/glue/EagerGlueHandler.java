package com.fkl.tasklet.job.application.service.glue;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.common.utils.ExecutorHttpUtil;
import com.fkl.tasklet.job.api.dto.GlueCompileDto;
import com.fkl.tasklet.job.domain.entity.JobScheduled;
import com.fkl.tasklet.job.domain.repository.JobScheduledRepository;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

/*
 * TODO：项目启动的时候把Eager的进行编译
 * */
/*
 * 预编译 每次创建/修改任务之后直接编译完成发送给对应的项目  （消耗本地资源  但在项目中比较快）
 * 1.创建/修改的时候直接推送给执行器让其本地编译
 * 2.执行的时候把 数据传递给执行器
 * 3.返回对应的执行数据
 * */
@Component
@Slf4j
public class EagerGlueHandler extends AbstractGlueHandler {
    @Resource
    private JobScheduledRepository jobScheduledRepository;

    @Resource
    @Qualifier("glueCompileExecutor")
    private ExecutorService executor;

    @Override
    public ResponseResult compile(JobScheduled jobScheduled) {
        // 修改glue更新时间
        jobScheduled.setGlueUpdateTime(System.currentTimeMillis());
        jobScheduledRepository.update(jobScheduled);

        // 通知执行器进行编译
        GlueCompileDto dto = GlueCompileDto.builder()
                .jobId(jobScheduled.getId())
                .glueSource(jobScheduled.getGlueSource())
                .className(jobScheduled.getJobHandler())
                .beanName(jobScheduled.getGlueBeanName())
                .glueUpdateTime(jobScheduled.getGlueUpdateTime())
                .glueType(jobScheduled.getGlueType())
                .build();

        List<CompletableFuture<ResponseResult>> futures = new ArrayList<>();
        for (String address : jobScheduled.getExecutorAddress().split(";")) {
            CompletableFuture<ResponseResult> future = CompletableFuture.supplyAsync(() -> {
                try {
                    ResponseResult compileResult = ExecutorHttpUtil.post(address + "/tasklet/glue/compile", null, dto, null);
                    if (!compileResult.isSuccess()) {
                        return compileResult;
                    }
                } catch (IOException e) {
                    log.error("执行器预编译失败，执行器地址：{}，失败原因：{}", address, e.getLocalizedMessage());
                    return ResponseResult.error(e.getLocalizedMessage());
                }
                return ResponseResult.success();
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

        return ResponseResult.success();
    }
}
