package com.fkl.tasklet.job.application.query.impl;

import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.job.api.request.ProjectGroupsListRequest;
import com.fkl.tasklet.job.application.query.JobProjectGroupsQryService;
import com.fkl.tasklet.job.domain.entity.JobProjectGroup;
import com.fkl.tasklet.job.domain.query.JobProjectGroupQuery;
import com.fkl.tasklet.job.domain.query.JobProjectsQuery;
import com.fkl.tasklet.job.domain.repository.JobProjectGroupsRepository;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class JobProjectGroupsQueryServiceImpl implements JobProjectGroupsQryService {
    @Resource
    private JobProjectGroupsRepository jobProjectGroupsRepository;

    @Override
    public ResponseResult list(ProjectGroupsListRequest request) {
        List<Long> idList = permissionCheck();
        JobProjectGroupQuery query = new JobProjectGroupQuery();
        query.setIdList(idList);
        query.setCreatorUserId(Objects.nonNull(request.getMyCreated()) && request.getMyCreated() ? CurrentUser.getUserId() : null);
        PageResponse<JobProjectGroup> page = jobProjectGroupsRepository.page(query, request.getPageNum(), request.getPageSize());
        return ResponseResult.success(page);
    }

    /*
     * 权限判断  admin管理员返回null 表示可以查看全部数据
     * */
    private List<Long> permissionCheck() {
        String role = CurrentUser.getUserRole();
        if ("admin".equals(role)) {
            return null;
        }
        // TODO：权限判断
        return null;
    }
}
