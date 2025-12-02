package com.fkl.tasklet.job.application.cmd.impl;

import cn.hutool.core.bean.BeanUtil;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.JobProjectAddRequest;
import com.fkl.tasklet.job.application.cmd.JobProjectsCmdService;
import com.fkl.tasklet.job.domain.entity.JobProject;
import com.fkl.tasklet.job.domain.query.JobProjectsQuery;
import com.fkl.tasklet.job.domain.repository.JobProjectsRepository;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;

@Service
public class JobProjectsCmdServiceImpl implements JobProjectsCmdService {
    @Resource
    private JobProjectsRepository jobProjectsRepository;

    @Override
    public ResponseResult add(JobProjectAddRequest request) {
        LocalDateTime now = LocalDateTime.now();
        Long userId = CurrentUser.getUserId();
        JobProject jobProject = BeanUtil.copyProperties(request, JobProject.class);

        JobProjectsQuery query = new JobProjectsQuery();
        query.setExecutorUuid(jobProject.getExecutorUuid());
        query.setProjectGroupId(jobProject.getProjectGroupId());
        query.setCode(jobProject.getCode());
        JobProject dbJobProject = jobProjectsRepository.selectOne(query);
        if (Objects.nonNull(dbJobProject)) {
            return ResponseResult.error("该项目编码【{}】在项目组中已存在", dbJobProject.getCode());
        }
        jobProject.setCreatedAt(now);
        jobProject.setUpdatedAt(now);
        jobProject.setCreatorUserId(userId);
        jobProject.setOrgId(CurrentUser.getOrganizationId());
        jobProjectsRepository.insert(jobProject);
        return ResponseResult.success();
    }
}
