package com.fkl.tasklet.job.application.query.impl;

import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.common.utils.CronUtils;
import com.fkl.tasklet.common.utils.TimeUtils;
import com.fkl.tasklet.job.api.request.ScheduledListRequest;
import com.fkl.tasklet.job.application.query.JobScheduledQueryService;
import com.fkl.tasklet.job.domain.entity.JobHandler;
import com.fkl.tasklet.job.domain.entity.JobProject;
import com.fkl.tasklet.job.domain.entity.JobProjectGroup;
import com.fkl.tasklet.job.domain.entity.JobScheduled;
import com.fkl.tasklet.job.domain.query.JobProjectGroupQuery;
import com.fkl.tasklet.job.domain.query.JobProjectsQuery;
import com.fkl.tasklet.job.domain.query.JobScheduledQuery;
import com.fkl.tasklet.job.domain.repository.JobHandlerRepository;
import com.fkl.tasklet.job.domain.repository.JobProjectGroupsRepository;
import com.fkl.tasklet.job.domain.repository.JobProjectsRepository;
import com.fkl.tasklet.job.domain.repository.JobScheduledRepository;
import com.fkl.tasklet.notice.api.facade.NoticeConfigFacade;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class JobScheduledQueryServiceImpl implements JobScheduledQueryService {
    @Resource
    private JobScheduledRepository jobScheduledRepository;
    @Resource
    private JobHandlerRepository jobHandlerRepository;
    @Value("${tasklet.time-zone}")
    private String timeZone;
    @Resource
    private NoticeConfigFacade noticeConfigFacade;
    @Resource
    private JobProjectsRepository jobProjectsRepository;
    @Resource
    private JobProjectGroupsRepository jobProjectGroupsRepository;

    @Override
    public ResponseResult list(ScheduledListRequest request) {
        List<Long> idList = permissionCheck();
        JobScheduledQuery query = new JobScheduledQuery();
        query.setIdList(idList);
        query.setCreatorUserId(Objects.nonNull(request.getMyCreated()) && request.getMyCreated() ? CurrentUser.getUserId() : null);
        query.setProjectId(request.getProjectId());
        PageResponse<JobScheduled> page = jobScheduledRepository.page(query, request.getPageNum(), request.getPageSize());
        return ResponseResult.success(page);
    }

    @Override
    public ResponseResult<JobScheduled> detail(Long id, Boolean fillLastHandler, Boolean fillProject, Boolean fillProjectGroup) {
        JobScheduled jobScheduled = jobScheduledRepository.selectById(id);

        if (fillLastHandler) {
            JobHandler lastHandler = jobHandlerRepository.selectJobLastData(jobScheduled.getId());
            jobScheduled.setLastHandler(lastHandler);
        }

        if (fillProject) {
            JobProject jobProject = jobProjectsRepository.selectOne(JobProjectsQuery.builder().id(jobScheduled.getProjectId()).build());
            jobScheduled.setJobProject(jobProject);
        }

        if (fillProjectGroup) {
            if (Objects.isNull(fillProject)) {
                JobProject jobProject = jobProjectsRepository.selectOne(JobProjectsQuery.builder().id(jobScheduled.getProjectId()).build());
                jobScheduled.setJobProject(jobProject);
            }
            if (Objects.nonNull(jobScheduled.getJobProject())) {
                JobProjectGroup jobProjectGroup = jobProjectGroupsRepository.selectOne(JobProjectGroupQuery.builder()
                        .id(jobScheduled.getJobProject().getProjectGroupId()).build());
                jobScheduled.setJobProjectGroup(jobProjectGroup);
            }
        }
        return ResponseResult.success(jobScheduled);
    }

    @Override
    public ResponseResult nextTriggerTime(Long id) {
        JobScheduled jobScheduled = jobScheduledRepository.selectById(id);
        if (Objects.isNull(jobScheduled)) {
            return ResponseResult.error("任务不存在");
        }
        List<Long> nextTriggerTimeList = CronUtils.getNextTriggerTimeList(jobScheduled.getCronExpression(), timeZone, 5);
        return ResponseResult.success(TimeUtils.currentTimeMillisToStringList(nextTriggerTimeList, timeZone));
    }

    @Override
    public ResponseResult getNoticeConfig() {
        return noticeConfigFacade.selectJobNoticeConfig();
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
