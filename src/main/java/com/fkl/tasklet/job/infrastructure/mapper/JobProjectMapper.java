package com.fkl.tasklet.job.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fkl.tasklet.job.domain.entity.JobProject;
import com.fkl.tasklet.job.domain.entity.JobProjectGroup;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface JobProjectMapper extends BaseMapper<JobProject> {
    void saveIfNotExist(@Param("dataList") List<JobProject> dataList);
}
