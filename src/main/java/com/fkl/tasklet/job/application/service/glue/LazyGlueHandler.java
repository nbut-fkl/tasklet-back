package com.fkl.tasklet.job.application.service.glue;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.domain.entity.JobScheduled;
import com.fkl.tasklet.job.domain.repository.JobScheduledRepository;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/*
 * 懒编译  在项目端首次执行的时候编译  (不消耗本地资源，但在项目中首次执行耗时、耗资源)
 * 1.创建/修改的时候记录更新任务的时间戳
 * 2.执行的时候把 更新任务的时间戳和其他数据传递给执行器
 * 3.执行器有本地缓存 任务id+对应更新的时间戳 如果不一致就重新编译
 * 4.返回对应的执行数据
 * */
@Component
public class LazyGlueHandler extends AbstractGlueHandler {

    @Resource
    private JobScheduledRepository jobScheduledRepository;

    @Override
    public ResponseResult compile(JobScheduled jobScheduled) {
        jobScheduled.setGlueUpdateTime(System.currentTimeMillis());
        jobScheduledRepository.update(jobScheduled);

        return ResponseResult.success();
    }

}
