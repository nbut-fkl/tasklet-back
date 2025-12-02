package com.fkl.tasklet.job.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fkl.tasklet.job.domain.entity.JobHandler;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface JobHandlerMapper extends BaseMapper<JobHandler> {
    void insertBatch(@Param("dataList") List<JobHandler> dataList);
}
