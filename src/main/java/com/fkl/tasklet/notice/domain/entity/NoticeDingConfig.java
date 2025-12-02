package com.fkl.tasklet.notice.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import javax.annotation.Nonnull;
import java.time.LocalDateTime;

/**
 * 通知-钉钉配置实体类
 */
@Data
@AllArgsConstructor
@Nonnull
@Builder
@TableName("notice_ding_config")
public class NoticeDingConfig {

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 组织ID
     */
    private Long orgId;

    /**
     * 创建用户ID
     */
    private Long userId;

    /**
     * 标题
     */
    private String title;

    /**
     * 备注
     */
    private String remark;

    /**
     * 钉钉群聊机器人密钥
     */
    private String secret;

    /**
     * 钉钉群聊机器人token
     */
    private String token;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 修改时间
     */
    private LocalDateTime updatedAt;

    /**
     * 是否删除 (0: 未删除, 1: 已删除)
     */
    private Boolean deleted;
}