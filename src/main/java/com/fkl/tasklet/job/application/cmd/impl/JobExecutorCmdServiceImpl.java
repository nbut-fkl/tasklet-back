package com.fkl.tasklet.job.application.cmd.impl;

import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.application.cmd.JobExecutorCmdService;
import com.fkl.tasklet.job.domain.entity.JobExecutor;
import com.fkl.tasklet.job.domain.repository.JobExecutorRepository;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class JobExecutorCmdServiceImpl implements JobExecutorCmdService {
    @Resource
    private JobExecutorRepository jobExecutorRepository;
    @Override
    public ResponseResult add(JobExecutor jobExecutor) {
        jobExecutor.setUniqueId(UUID.randomUUID().toString());
        jobExecutorRepository.saveOrUpdate(jobExecutor);
        return ResponseResult.success();
    }
}
