package com.fkl.tasklet.job.application.cmd.impl;

import cn.hutool.core.bean.BeanUtil;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.JobProjectGroupAddRequest;
import com.fkl.tasklet.job.application.cmd.JobProjectGroupsCmdService;
import com.fkl.tasklet.job.domain.entity.JobProjectGroup;
import com.fkl.tasklet.job.domain.query.JobProjectGroupQuery;
import com.fkl.tasklet.job.domain.repository.JobProjectGroupsRepository;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;

@Service
public class JobProjectGroupsCmdServiceImpl implements JobProjectGroupsCmdService {
    @Resource
    private JobProjectGroupsRepository jobProjectGroupsRepository;

    @Override
    public ResponseResult add(JobProjectGroupAddRequest request) {
        Long orgId = CurrentUser.getOrganizationId();
        Long userId = CurrentUser.getUserId();
        LocalDateTime now = LocalDateTime.now();

        JobProjectGroup jobProjectGroup = BeanUtil.copyProperties(request, JobProjectGroup.class);

        JobProjectGroupQuery query = new JobProjectGroupQuery();
        query.setExecutorUuid(jobProjectGroup.getExecutorUuid());
        query.setCode(jobProjectGroup.getCode());
        JobProjectGroup dbJobProjectGroup = jobProjectGroupsRepository.selectOne(query);
        if (Objects.nonNull(dbJobProjectGroup)) {
            return ResponseResult.error("执行器对应的项目组编号【{}】已存在", query.getCode());
        }

        jobProjectGroup.setOrgId(orgId);
        jobProjectGroup.setCreatorUserId(userId);
        jobProjectGroup.setCreatedAt(now);
        jobProjectGroup.setUpdatedAt(now);
        jobProjectGroupsRepository.insert(jobProjectGroup);
        return ResponseResult.success();
    }
}
