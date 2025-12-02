package com.fkl.tasklet.job.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 任务执行器实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JobExecutor {

    /**
     * 执行器ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /*
    * 组织ID
    * */
    private Long orgId;

    /**
     * 执行器唯一ID
     */
    private String uniqueId;

    /**
     * 执行器名称
     */
    private String name;

    /**
     * 执行器类型  
     * 1：自动注册  
     * 2：手动创建
     */
    private Integer type;

    /**
     * 执行器地址
     */
    private String address;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 最后心跳时间
     */
    private LocalDateTime lastHeartbeat;
}