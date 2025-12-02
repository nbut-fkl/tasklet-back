package com.fkl.tasklet.message.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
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
@TableName("message_bind")
public class MessageBind {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private String uniqueId;
    private Long orgId;
    private Long userId;
    private String exchangeUniqueId;
    private String queueUniqueId;
    private String routingKey;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean fixed;

    @TableField(exist = false)
    private MessageExchange messageExchange;
    @TableField(exist = false)
    private MessageQueue messageQueue;
}