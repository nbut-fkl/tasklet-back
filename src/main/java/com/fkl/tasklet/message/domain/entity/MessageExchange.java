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
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("message_exchange")
public class MessageExchange {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private String uniqueId;
    private Long orgId;          // 组织ID（建议字段名更准确）
    private Long userId;         // 创建用户ID
    private String name;
    private String remark;
    private String type;
    private String arguments;    // JSON 字段，可用 String 或自定义 Map/JsonNode
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean fixed;
    /*
     * 交换机和队列对应的绑定关系
     * */
    @TableField(exist = false)
    private List<MessageBind> messageBindList;
}