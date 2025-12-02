package com.fkl.tasklet.job.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fkl.tasklet.job.domain.entity.JobProjectGroup;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface JobProjectGroupMapper extends BaseMapper<JobProjectGroup> {
    void saveIfNotExist(@Param("dataList") List<JobProjectGroup> dataList);
}
