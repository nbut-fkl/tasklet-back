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
@TableName("notice_config")
public class NoticeConfig {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id; // ID

    private String application; // 应用

    private String title; // 标题

    private String remark; // 备注

    private Long orgId; // 组织ID

    private Long userId; // 创建用户ID

    private String noticeWay; // 通知方式: email, dd, wChat, sms

    private String noticeType; // 通知类型: info, success, warn, error, all

    private String noticeBehavior; // 通知行为: trigger, timeout, finish, stepCallback

    private String email; // 邮箱 分号分隔

    private String sms; // 发送短信手机号 分号分隔

    private String dingDing; // 钉钉 分号分隔

    private String weChat; // 微信 分号分隔

    private LocalDateTime createdAt; // 创建时间

    private LocalDateTime updatedAt; // 修改时间
}