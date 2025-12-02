package com.fkl.tasklet.job.domain.repository;

import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.job.domain.entity.JobHandler;
import com.fkl.tasklet.job.domain.query.JobHandlerQuery;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface JobHandlerRepository {
    void insertBatch(List<JobHandler> dataList);

    JobHandler selectByUniqueId(String uniqueId);

    void update(JobHandler jobHandler);

    void insertData(JobHandler jobHandler);

    void saveOrUpdate(JobHandler jobHandler);

    JobHandler selectJobLastData(Long jobId);

    PageResponse<JobHandler> selectPage(JobHandlerQuery query, Integer pageNum, Integer pageSize);

    List<JobHandler> selectList(JobHandlerQuery query);

    Long selectTotal(JobHandlerQuery query);
}
