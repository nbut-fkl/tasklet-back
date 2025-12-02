package com.fkl.tasklet.notice.api.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NoticeConfigDto {
    private Long id; // ID

    private String application; // 应用
    private String applicationName;

    private String title; // 标题

    private String remark; // 备注

    private Long userId; // 创建用户ID
    private String realName; // 用户名称

    private List<String> noticeWay; // 通知方式: email, dd, wChat, sms
    private List<String> noticeWayName; // 通知方式名称 邮箱、钉钉、微信、短信

    private List<String> noticeType; // 通知类型: info, success, warn, error, all
    private List<String> noticeTypeName; // 通知类型名称

    private List<String> noticeBehavior; // 通知行为: trigger, timeout, finish, stepCallback
    private List<String> noticeBehaviorName; // 通知行为名称


    private List<String> email; // 邮箱 分号分隔

    private List<String> sms; // 发送短信手机号 分号分隔

    private List<String> dingDing; // 钉钉 分号分隔

    private List<String> weChat; // 微信 分号分隔

    private LocalDateTime createdAt; // 创建时间

    private LocalDateTime updatedAt; // 修改时间
}