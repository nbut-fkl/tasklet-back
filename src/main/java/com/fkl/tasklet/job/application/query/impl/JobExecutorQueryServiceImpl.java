package com.fkl.tasklet.job.application.query.impl;

import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.JobExecutorListRequest;
import com.fkl.tasklet.job.application.query.JobExecutorQueryService;
import com.fkl.tasklet.job.domain.entity.JobExecutor;
import com.fkl.tasklet.job.domain.query.JobExecutorQuery;
import com.fkl.tasklet.job.domain.repository.JobExecutorRepository;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class JobExecutorQueryServiceImpl implements JobExecutorQueryService {
    @Resource
    private JobExecutorRepository jobExecutorRepository;

    @Override
    public ResponseResult list(JobExecutorListRequest request) {
        JobExecutorQuery query = new JobExecutorQuery();
        query.setName(request.getName());
        PageResponse<JobExecutor> response = jobExecutorRepository.page(query, request.getPageSize(), request.getPageNum());
        return ResponseResult.success(response);
    }

    @Override
    public ResponseResult<JobExecutor> selectById(Long id) {
        return ResponseResult.success(jobExecutorRepository.selectById(id));
    }
}
