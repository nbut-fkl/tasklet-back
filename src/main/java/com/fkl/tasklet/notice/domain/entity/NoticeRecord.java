package com.fkl.tasklet.notice.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("notice_record")
public class NoticeRecord {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id; // ID

    private String application; // 应用

    private Long orgId; // 组织ID

    private Long jobId; // 任务ID

    private Long executorId; // 执行器ID

    private String groupName; // 注意：原表是 int 类型，但字段名像字符串，建议确认是否应为 varchar

    private String projectName; // 同上

    private String jobName; // 同上

    private String title; // 标题

    private String content; // 通知内容

    private Integer level; // 通知级别

    private String levelType; // 警告级别类型

    private String jobNoticeConfig; // 通知配置数据json（可考虑用 Map<String, Object> 或自定义对象，但数据库是 json 字符串）

    private LocalDateTime createdAt; // 创建时间

    private Integer dingCount;

    private Integer emailCount;

    private Integer smsCount;

    private Integer wechatCount;
}