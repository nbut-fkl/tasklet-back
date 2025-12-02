package com.fkl.tasklet.job.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fkl.tasklet.job.domain.entity.JobProjectGroup;
import com.fkl.tasklet.job.domain.entity.JobScheduled;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface JobScheduleMapper extends BaseMapper<JobScheduled> {

    void saveIfNotExist(@Param("dataList") List<JobScheduled> dataList);

    List<JobScheduled> selectByExecutorUuid(@Param("executorUUID") String executorUUID);

    void removeByExecutorUuid(@Param("executorUUID") String executorUUID);

    Long countByExecutorUuidAndProjectId(@Param("executorUuid") String executorUuid, @Param("projectId") Long projectId);
}
