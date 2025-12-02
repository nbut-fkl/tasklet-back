package com.fkl.tasklet.message.domain.entity;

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
@TableName("message_content")
public class MessageContent {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private String uniqueId;
    private Long orgId;
    private String exchangeUniqueId;
    private String queueUniqueId;
    private String routingKey;
    private String content;      // JSON 字段，存储消息体
    private Boolean consume;
    private Integer retryNumber;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}